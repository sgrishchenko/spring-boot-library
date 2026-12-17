package com.example.library.gateway

import com.github.tomakehurst.wiremock.WireMockServer
import com.github.tomakehurst.wiremock.client.WireMock.*
import com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.web.servlet.assertj.MockMvcTester

@SpringBootTest
@AutoConfigureMockMvc
class GatewayRoutesTest @Autowired constructor(private val mvc: MockMvcTester) {
    @BeforeEach
    fun reset() = backend.resetAll()

    @Test
    fun `routes book requests without api prefix`() {
        backend.stubFor(get("/books/1").willReturn(okJson("""{"id":1,"title":"Dune","copies":2}""")))
        assertThat(mvc.get().uri("/api/books/1"))
            .hasStatusOk()
            .bodyJson().isLenientlyEqualTo("""{"id":1,"title":"Dune","copies":2}""")
        backend.verify(getRequestedFor(urlEqualTo("/books/1")))
    }

    @Test
    fun `routes reservation requests without api prefix`() {
        backend.stubFor(get("/reservations").willReturn(okJson("""[]""")))
        assertThat(mvc.get().uri("/api/reservations"))
            .hasStatusOk()
            .bodyJson().isStrictlyEqualTo("""[]""")
        backend.verify(getRequestedFor(urlEqualTo("/reservations")))
    }

    @Test
    fun `routes loan post with body`() {
        backend.stubFor(post("/loans").willReturn(okJson("""{"id":1,"bookId":1,"title":"Dune","member":"Lokesh"}""").withStatus(201)))
        assertThat(mvc.post().uri("/api/loans").contentType(MediaType.APPLICATION_JSON)
            .content("""{"bookId":1,"member":"Lokesh"}"""))
            .hasStatus(HttpStatus.CREATED)
        backend.verify(postRequestedFor(urlEqualTo("/loans"))
            .withRequestBody(equalToJson("""{"bookId":1,"member":"Lokesh"}""")))
    }

    @Test
    fun `routes outbox requests to loan service without api prefix`() {
        val entries = """[{"loanId":1,"nextAttemptAt":"2026-01-01T00:00:00Z"}]"""
        backend.stubFor(get("/outbox").willReturn(okJson(entries)))

        assertThat(mvc.get().uri("/api/outbox"))
            .hasStatusOk()
            .bodyJson().isStrictlyEqualTo(entries)
        backend.verify(getRequestedFor(urlEqualTo("/outbox")))
    }

    @Test
    fun `unknown path is not routed`() {
        assertThat(mvc.get().uri("/api/members/1")).hasStatus(HttpStatus.NOT_FOUND)
    }

    companion object {
        private val backend = WireMockServer(wireMockConfig().dynamicPort().http2PlainDisabled(true)).apply { start() }

        @JvmStatic
        @DynamicPropertySource
        fun serviceUrls(registry: DynamicPropertyRegistry) {
            registry.add("library.book-service", backend::baseUrl)
            registry.add("library.loan-service", backend::baseUrl)
        }

        @JvmStatic
        @AfterAll
        fun stop() = backend.stop()
    }
}
