package com.example.library.loan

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
    private lateinit var bookCatalog: BookCatalog

    @MockitoBean
    private lateinit var loans: LoanRepository

    @Test
    fun `borrowing an available book creates and lists a loan`() {
        given(bookCatalog.findBook(1L)).willReturn(Book(1L, "Dune", 2))
        val loan = Loan(1L, 1L, "Dune", "Alice")
        given(loans.save(Loan(bookId = 1L, title = "Dune", member = "Alice"))).willReturn(loan)
        given(loans.findAll()).willReturn(listOf(loan))

        assertThat(borrow(bookId = 1L))
            .hasStatus(HttpStatus.CREATED)
            .bodyJson()
            .isLenientlyEqualTo("""{"bookId":1,"title":"Dune","member":"Alice"}""")
        assertThat(mvc.get().uri("/loans"))
            .hasStatusOk()
            .bodyText()
            .contains("\"bookId\":1", "\"member\":\"Alice\"")
    }

    @Test
    fun `borrowing an unavailable book returns a conflict`() {
        given(bookCatalog.findBook(2L)).willReturn(Book(2L, "Clean Code", 0))

        assertThat(borrow(bookId = 2L))
            .hasStatus(HttpStatus.CONFLICT)
    }

    private fun borrow(bookId: Long): MockMvcTester.MockMvcRequestBuilder =
        mvc.post().uri("/loans")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""{"bookId":$bookId,"member":"Alice"}""")
}
