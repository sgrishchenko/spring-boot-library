package com.example.library.loan

import com.example.library.loan.client.Book
import com.example.library.loan.client.BookClient
import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class LoanControllerTests {
    @Test
    fun `borrowing an available book creates and lists a loan`() {
        val controller = controllerFor(Book("1", "Dune", 2))

        val loan = controller.borrow(LoanRequest("1", "Alice"))

        assertEquals(Loan(1, "1", "Dune", "Alice"), loan)
        assertEquals(listOf(loan), controller.all().toList())
    }

    @Test
    fun `borrowing an unavailable book returns a conflict without creating a loan`() {
        val controller = controllerFor(Book("2", "Clean Code", 0))

        val error = assertFailsWith<ResponseStatusException> {
            controller.borrow(LoanRequest("2", "Alice"))
        }

        assertEquals(HttpStatus.CONFLICT, error.statusCode)
        assertEquals(emptyList(), controller.all().toList())
    }

    private fun controllerFor(book: Book): LoanController {
        val client = object : BookClient {
            override fun getBook(id: String): Book = book
        }
        return LoanController(BookCatalog(client))
    }
}
