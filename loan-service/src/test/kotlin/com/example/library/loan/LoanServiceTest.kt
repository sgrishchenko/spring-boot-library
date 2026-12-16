package com.example.library.loan

import com.github.tomakehurst.wiremock.WireMockServer
import com.github.tomakehurst.wiremock.client.WireMock.*
import com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig
import io.github.resilience4j.circuitbreaker.CircuitBreaker
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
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
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.`when`

@SpringBootTest(properties = ["spring.http.serviceclient.books.read-timeout=500ms", "spring.autoconfigure.exclude=org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration"])
@AutoConfigureMockMvc
@AutoConfigureTracing
class LoanServiceTest @Autowired constructor(
    private val mvc: MockMvcTester,
    private val circuitBreakers: CircuitBreakerRegistry,
) {
    @MockitoBean
    private lateinit var loans: LoanRepository

    @BeforeEach
    fun reset() {
        bookService.resetAll()
        circuitBreakers.circuitBreaker("books").reset()
        `when`(loans.save(any(Loan::class.java))).thenAnswer { invocation ->
            invocation.getArgument<Loan>(0).copy(id = 1L)
        }
    }

    @Test
    fun `creates loan and propagates trace context`() {
        bookService.stubFor(get("/books/1").willReturn(okJson("""{"id":1,"title":"Dune","copies":2}""")))

        assertThat(borrow(1L))
            .hasStatus(HttpStatus.CREATED)
            .bodyJson()
            .isLenientlyEqualTo("""{"bookId":1,"title":"Dune","member":"Lokesh"}""")
        bookService.verify(getRequestedFor(urlEqualTo("/books/1"))
            .withHeader("traceparent", matching("00-[0-9a-f]{32}-[0-9a-f]{16}-[0-9a-f]{2}")))
    }

    @Test
    fun `rejects loan when no copies are left`() {
        bookService.stubFor(get("/books/2").willReturn(okJson("""{"id":2,"title":"Clean Code","copies":0}""")))
        assertThat(borrow(2L)).hasStatus(HttpStatus.CONFLICT)
    }

    @Test
    fun `unknown book is not retried`() {
        bookService.stubFor(get("/books/9").willReturn(aResponse().withStatus(404)))
        assertThat(borrow(9L)).hasStatus(HttpStatus.NOT_FOUND)
        bookService.verify(1, getRequestedFor(urlEqualTo("/books/9")))
    }

    @Test
    fun `retries three times then opens circuit`() {
        bookService.stubFor(get("/books/1").willReturn(aResponse().withStatus(503)))
        assertThat(borrow(1L)).hasStatus(HttpStatus.SERVICE_UNAVAILABLE)
        bookService.verify(3, getRequestedFor(urlEqualTo("/books/1")))

        assertThat(borrow(1L)).hasStatus(HttpStatus.SERVICE_UNAVAILABLE)
        bookService.verify(4, getRequestedFor(urlEqualTo("/books/1")))
        assertThat(circuitBreakers.circuitBreaker("books").state).isEqualTo(CircuitBreaker.State.OPEN)

        assertThat(borrow(1L)).hasStatus(HttpStatus.SERVICE_UNAVAILABLE)
        bookService.verify(4, getRequestedFor(urlEqualTo("/books/1")))
    }

    @Test
    fun `slow book service times out`() {
        bookService.stubFor(get("/books/1").willReturn(
            okJson("""{"id":1,"title":"Dune","copies":2}""").withFixedDelay(2_000),
        ))
        val start = System.currentTimeMillis()
        assertThat(borrow(1L)).hasStatus(HttpStatus.SERVICE_UNAVAILABLE)
        assertThat(System.currentTimeMillis() - start).isLessThan(4_000)
    }

    private fun borrow(bookId: Long): MockMvcTester.MockMvcRequestBuilder =
        mvc.post().uri("/loans").contentType(MediaType.APPLICATION_JSON)
            .content("""{"bookId":$bookId,"member":"Lokesh"}""")

    companion object {
        private val bookService = WireMockServer(wireMockConfig().dynamicPort().http2PlainDisabled(true)).apply { start() }

        @JvmStatic
        @DynamicPropertySource
        fun bookServiceUrl(registry: DynamicPropertyRegistry) {
            registry.add("spring.http.serviceclient.books.base-url", bookService::baseUrl)
        }

        @JvmStatic
        @AfterAll
        fun stop() = bookService.stop()
    }
}
