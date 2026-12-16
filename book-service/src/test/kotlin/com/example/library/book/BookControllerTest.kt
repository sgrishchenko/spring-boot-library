package com.example.library.book

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.Mockito.`when`
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.http.HttpStatus
import org.springframework.test.web.servlet.assertj.MockMvcTester
import org.springframework.test.context.bean.override.mockito.MockitoBean
import java.util.Optional

@WebMvcTest(BookController::class)
class BookControllerTest @Autowired constructor(private val mvc: MockMvcTester) {
    @MockitoBean
    private lateinit var books: BookRepository

    @Test
    fun `returns book by id`() {
        `when`(books.findById(1L)).thenReturn(Optional.of(Book(1L, "Dune", 2)))
        assertThat(mvc.get().uri("/books/1"))
            .hasStatusOk()
            .bodyJson()
            .isLenientlyEqualTo("""{"id":1,"title":"Dune","copies":2}""")
    }

    @Test
    fun `returns 404 for unknown book`() {
        `when`(books.findById(9L)).thenReturn(Optional.empty())
        assertThat(mvc.get().uri("/books/9"))
            .hasStatus(HttpStatus.NOT_FOUND)
    }

    @Test
    fun `returns all books`() {
        `when`(books.findAll()).thenReturn(listOf(Book(1L, "Dune", 2)))
        assertThat(mvc.get().uri("/books"))
            .hasStatusOk()
            .bodyJson()
            .isLenientlyEqualTo("""[{"id":1,"title":"Dune","copies":2}]""")
    }
}
