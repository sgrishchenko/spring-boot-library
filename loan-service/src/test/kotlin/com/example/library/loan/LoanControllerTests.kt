package com.example.library.loan

import com.example.library.loan.client.Book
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
class LoanControllerTests @Autowired constructor(private val mvc: MockMvcTester) {
    @MockitoBean
    private lateinit var bookCatalog: BookCatalog

    @Test
    fun `borrowing an available book creates and lists a loan`() {
        given(bookCatalog.findBook("1")).willReturn(Book("1", "Dune", 2))

        assertThat(borrow(bookId = "1"))
            .hasStatus(HttpStatus.CREATED)
            .bodyJson()
            .isLenientlyEqualTo("""{"bookId":"1","title":"Dune","member":"Alice"}""")
        assertThat(mvc.get().uri("/loans"))
            .hasStatusOk()
            .bodyText()
            .contains("\"bookId\":\"1\"", "\"member\":\"Alice\"")
    }

    @Test
    fun `borrowing an unavailable book returns a conflict`() {
        given(bookCatalog.findBook("2")).willReturn(Book("2", "Clean Code", 0))

        assertThat(borrow(bookId = "2"))
            .hasStatus(HttpStatus.CONFLICT)
    }

    private fun borrow(bookId: String): MockMvcTester.MockMvcRequestBuilder =
        mvc.post().uri("/loans")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""{"bookId":"$bookId","member":"Alice"}""")
}
