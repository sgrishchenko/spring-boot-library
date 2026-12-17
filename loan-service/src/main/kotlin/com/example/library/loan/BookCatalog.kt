package com.example.library.loan

import java.util.UUID
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker
import io.github.resilience4j.retry.annotation.Retry
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class BookCatalog(private val bookClient: BookClient) {
    @Retry(name = "books")
    @CircuitBreaker(name = "books")
    fun findBook(id: Long): Book {
        log.info("Calling book-service for book {}", id)
        return bookClient.getBook(id)
    }

    @Retry(name = "books")
    @CircuitBreaker(name = "books")
    fun reserve(reservationId: UUID, bookId: Long): Reservation =
        bookClient.reserve(reservationId, ReservationRequest(bookId))

    companion object {
        private val log = LoggerFactory.getLogger(BookCatalog::class.java)
    }
}
