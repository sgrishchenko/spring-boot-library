package com.example.library.loan

import java.util.UUID
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.BDDMockito.given
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.assertj.MockMvcTester

@WebMvcTest(LoanController::class)
class LoanControllerTest @Autowired constructor(private val mvc: MockMvcTester) {
    @MockitoBean
    private lateinit var saga: LoanSaga
    @MockitoBean
    private lateinit var loans: LoanRepository

    @Test
    fun `pending loan is accepted`() {
        given(saga.start(LoanRequest(1, "Alice"))).willReturn(Loan(1, 1, "Alice", UUID.fromString("123e4567-e89b-12d3-a456-426614174000"), LoanStatus.PENDING))
        assertThat(mvc.post().uri("/loans").contentType(MediaType.APPLICATION_JSON)
            .content("""{"bookId":1,"member":"Alice"}"""))
            .hasStatus(HttpStatus.ACCEPTED).bodyText().contains("PENDING")
    }
}
