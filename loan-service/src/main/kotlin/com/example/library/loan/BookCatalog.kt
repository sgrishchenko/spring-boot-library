package com.example.library.loan

import java.util.UUID
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker
import io.github.resilience4j.retry.annotation.Retry
import org.springframework.stereotype.Service

@Service
class BookCatalog(private val bookClient: BookClient) {
    @Retry(name = "books")
    @CircuitBreaker(name = "books")
    fun reserve(reservationId: UUID, bookId: Long): Reservation =
        bookClient.reserve(reservationId, ReservationRequest(bookId))

}
