package com.example.library.book

import java.util.UUID
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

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
            if (existing.bookId != bookId) {
                log.warn("Reservation ID conflict: reservationId={}, requestedBookId={}, existingBookId={}", id, bookId, existing.bookId)
                throw ReservationIdConflictException()
            }
            log.debug("Existing reservation returned: reservationId={}, bookId={}, status={}", id, bookId, existing.status)
            return existing
        }
        val updated = books.decreaseAvailableCopies(bookId)
        val result = Reservation(id, bookId, if (updated == 0) ReservationStatus.REJECTED else ReservationStatus.RESERVED)
        reservations.updateStatus(id, result.status)
        log.info("Reservation processed within transaction: reservationId={}, bookId={}, status={}", id, bookId, result.status)
        return result
    }

    companion object {
        private val log = LoggerFactory.getLogger(ReservationService::class.java)
    }
}
