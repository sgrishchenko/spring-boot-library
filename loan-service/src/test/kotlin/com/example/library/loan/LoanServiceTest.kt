package com.example.library.loan

import com.github.tomakehurst.wiremock.WireMockServer
import com.github.tomakehurst.wiremock.client.WireMock.*
import com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig
import io.github.resilience4j.circuitbreaker.CircuitBreaker
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry
import java.util.Optional
import java.util.UUID
import java.util.concurrent.TimeUnit
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.mockito.ArgumentMatchers.any
import org.mockito.ArgumentMatchers.eq
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.micrometer.tracing.test.autoconfigure.AutoConfigureTracing
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.assertj.MockMvcTester

@SpringBootTest(
    properties = [
        "spring.autoconfigure.exclude=org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration",
        "spring.http.serviceclient.books.read-timeout=500ms",
        "loan.outbox.enabled=false"
    ]
)
@AutoConfigureMockMvc
@AutoConfigureTracing
class LoanServiceTest @Autowired constructor(
    private val mvc: MockMvcTester,
    private val circuitBreakers: CircuitBreakerRegistry
) {
    @MockitoBean
    private lateinit var loans: LoanRepository
    
    @MockitoBean
    private lateinit var outbox: LoanTransactionService

    @MockitoBean
    private lateinit var outboxRepository: LoanOutboxRepository

    @BeforeEach
    fun reset() {
        bookService.resetAll()
        circuitBreakers.circuitBreaker("books").reset()
        val placeholder = Loan(bookId = 0, member = "", reservationId = UUID.randomUUID(), status = LoanStatus.PENDING)
        `when`(outbox.create(any(Loan::class.java) ?: placeholder)).thenAnswer { 
            it.getArgument<Loan>(0).copy(id = 1) 
        }
        for (status in listOf(LoanStatus.CONFIRMED, LoanStatus.REJECTED)) {
            `when`(outbox.complete(any(Loan::class.java) ?: placeholder, eq(status) ?: status)).thenAnswer {
                it.getArgument<Loan>(0).copy(status = status)
            }
        }
    }

    @Test
    fun `reservation confirms loan`() {
        bookService.stubFor(put(urlMatching("/reservations/.*")).willReturn(okJson("""{"id":"$reservationId","bookId":1,"status":"RESERVED"}""")))
        assertThat(borrow()).hasStatus(HttpStatus.CREATED).bodyText().contains("CONFIRMED")
        bookService.verify(
            putRequestedFor(urlMatching("/reservations/.*"))
                .withRequestBody(equalToJson("""{"bookId":1}"""))
                .withHeader("traceparent", matching("00-[0-9a-f]{32}-[0-9a-f]{16}-[0-9a-f]{2}"))
        )
    }

    @Test
    fun `reservation rejection rejects loan`() {
        bookService.stubFor(put(urlMatching("/reservations/.*")).willReturn(okJson("""{"id":"$reservationId","bookId":1,"status":"REJECTED"}""")))
        assertThat(borrow()).hasStatus(HttpStatus.CONFLICT).bodyText().contains("REJECTED")
    }

    @Test
    fun `reservation id conflict rejects loan without retrying`() {
        bookService.stubFor(put(urlMatching("/reservations/.*")).willReturn(aResponse().withStatus(409)))

        assertThat(borrow()).hasStatus(HttpStatus.CONFLICT).bodyText().contains("REJECTED")
        bookService.verify(1, putRequestedFor(urlMatching("/reservations/.*")))
    }

    @Test
    fun `reservation errors are retried and open the circuit`() {
        bookService.stubFor(put(urlMatching("/reservations/.*")).willReturn(aResponse().withStatus(503)))

        assertThat(borrow()).hasStatus(HttpStatus.ACCEPTED).bodyText().contains("PENDING")
        bookService.verify(3, putRequestedFor(urlMatching("/reservations/.*")))
        // All attempts for a saga must use the same idempotency key.
        assertThat(bookService.allServeEvents.map { it.request.url }.distinct()).hasSize(1)

        assertThat(borrow()).hasStatus(HttpStatus.ACCEPTED).bodyText().contains("PENDING")
        bookService.verify(4, putRequestedFor(urlMatching("/reservations/.*")))
        assertThat(circuitBreakers.circuitBreaker("books").state).isEqualTo(CircuitBreaker.State.OPEN)

        assertThat(borrow()).hasStatus(HttpStatus.ACCEPTED).bodyText().contains("PENDING")
        bookService.verify(4, putRequestedFor(urlMatching("/reservations/.*")))
    }

    @ParameterizedTest
    @ValueSource(ints = [404, 422])
    fun `unexpected client error pauses automatic delivery but allows manual retry`(status: Int) {
        bookService.stubFor(put(urlMatching("/reservations/.*")).willReturn(aResponse().withStatus(status)))
        assertThat(borrow()).hasStatus(HttpStatus.ACCEPTED).bodyText().contains("PENDING")
        bookService.verify(1, putRequestedFor(urlMatching("/reservations/.*")))

        val reservationPath = bookService.allServeEvents.single().request.url
        val id = UUID.fromString(reservationPath.substringAfterLast('/'))
        val pending = Loan(1, 1, "Alice", id, LoanStatus.PENDING)
        verify(outbox).pause(pending)

        `when`(loans.findById(1L)).thenReturn(Optional.of(pending))
        bookService.stubFor(put(urlEqualTo(reservationPath)).willReturn(
            okJson("""{"id":"$id","bookId":1,"status":"RESERVED"}""")
        ))

        assertThat(mvc.post().uri("/loans/1/retry")).hasStatus(HttpStatus.CREATED).bodyText().contains("CONFIRMED")
        bookService.verify(2, putRequestedFor(urlEqualTo(reservationPath)))
    }

    @Test
    fun `slow reservation leaves loan pending after timeout`() {
        bookService.stubFor(
            put(urlMatching("/reservations/.*")).willReturn(
                okJson("""{"id":"$reservationId","bookId":1,"status":"RESERVED"}""").withFixedDelay(2_000),
            )
        )
        val start = System.nanoTime()
        assertThat(borrow()).hasStatus(HttpStatus.ACCEPTED).bodyText().contains("PENDING")
        assertThat(TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start)).isLessThan(4_000)
        bookService.verify(3, putRequestedFor(urlMatching("/reservations/.*")))
    }

    private fun borrow() = mvc.post().uri("/loans").contentType(MediaType.APPLICATION_JSON)
        .content("""{"bookId":1,"member":"Alice"}""")

    companion object {
        private val reservationId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000")
        private val bookService =
            WireMockServer(wireMockConfig().dynamicPort().http2PlainDisabled(true)).apply { start() }

        @JvmStatic
        @DynamicPropertySource
        fun url(registry: DynamicPropertyRegistry) {
            registry.add("spring.http.serviceclient.books.base-url", bookService::baseUrl)
        }

        @JvmStatic
        @AfterAll
        fun stop() = bookService.stop()
    }
}
