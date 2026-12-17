package com.example.library.book

import java.util.UUID
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import org.springframework.http.HttpStatus

@Service
class ReservationService(
    private val reservations: ReservationRepository,
    private val books: BookRepository,
) {
    fun all(): Collection<Reservation> = reservations.findAll().toList()

    @Transactional
    fun reserve(id: UUID, bookId: Long): Reservation {
        // The unique key serializes duplicate deliveries, including concurrent ones.
        val inserted = reservations.insertIfAbsent(id, bookId, ReservationStatus.PROCESSING)
        if (inserted == 0) {
            val existing = reservations.findById(id).orElseThrow()
            if (existing.bookId != bookId) throw ResponseStatusException(HttpStatus.CONFLICT, "Reservation ID already used for another book")
            return existing
        }
        val updated = books.decreaseAvailableCopies(bookId)
        val result = Reservation(id, bookId, if (updated == 0) ReservationStatus.REJECTED else ReservationStatus.RESERVED)
        reservations.updateStatus(id, result.status)
        return result
    }
}
