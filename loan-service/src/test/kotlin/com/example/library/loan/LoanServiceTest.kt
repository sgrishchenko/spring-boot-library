package com.example.library.loan

import com.github.tomakehurst.wiremock.WireMockServer
import com.github.tomakehurst.wiremock.client.WireMock.*
import com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.`when`
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.assertj.MockMvcTester

@SpringBootTest(properties = ["spring.autoconfigure.exclude=org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration"])
@AutoConfigureMockMvc
class LoanServiceTest @Autowired constructor(private val mvc: MockMvcTester) {
    @MockitoBean
    private lateinit var loans: LoanRepository

    @BeforeEach
    fun reset() {
        bookService.resetAll()
        `when`(loans.save(any(Loan::class.java))).thenAnswer { it.getArgument<Loan>(0).copy(id = 1L) }
    }

    @Test
    fun `reservation confirms loan`() {
        bookService.stubFor(put(urlMatching("/reservations/.*")).willReturn(okJson("""{"bookId":1,"status":"RESERVED"}""")))
        assertThat(borrow()).hasStatus(HttpStatus.CREATED).bodyText().contains("CONFIRMED")
        bookService.verify(putRequestedFor(urlMatching("/reservations/.*")).withRequestBody(equalToJson("""{"bookId":1}""")))
    }

    @Test
    fun `reservation rejection rejects loan`() {
        bookService.stubFor(put(urlMatching("/reservations/.*")).willReturn(okJson("""{"bookId":1,"status":"REJECTED"}""")))
        assertThat(borrow()).hasStatus(HttpStatus.CONFLICT).bodyText().contains("REJECTED")
    }

    private fun borrow() = mvc.post().uri("/loans").contentType(MediaType.APPLICATION_JSON)
        .content("""{"bookId":1,"member":"Alice"}""")

    companion object {
        private val bookService = WireMockServer(wireMockConfig().dynamicPort().http2PlainDisabled(true)).apply { start() }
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
