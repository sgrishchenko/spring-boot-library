package com.example.library.loan

import com.example.library.loan.client.Book
import com.example.library.loan.client.BookClient
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker
import io.github.resilience4j.retry.annotation.Retry
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class BookCatalog(private val bookClient: BookClient) {
    @Retry(name = "books")
    @CircuitBreaker(name = "books")
    fun findBook(id: String): Book {
        log.info("Calling book-service for book {}", id)
        return bookClient.getBook(id)
    }

    companion object {
        private val log = LoggerFactory.getLogger(BookCatalog::class.java)
    }
}
