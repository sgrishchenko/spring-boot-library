package com.example.library.book

import java.util.UUID
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import org.springframework.http.HttpStatus

@Service
class ReservationService(private val jdbc: JdbcTemplate) {
    @Transactional
    fun reserve(id: UUID, bookId: Long): Reservation {
        // The unique key serializes duplicate deliveries, including concurrent ones.
        val inserted = jdbc.update(
            "INSERT INTO reservations (id, book_id, status) VALUES (?, ?, ?) ON CONFLICT DO NOTHING",
            id, bookId, ReservationStatus.PROCESSING.name
        )
        if (inserted == 0) {
            val existing = jdbc.queryForObject(
                "SELECT book_id, status FROM reservations WHERE id = ?",
                { rs, _ -> Reservation(rs.getLong(1), ReservationStatus.valueOf(rs.getString(2))) }, id
            )
            if (existing.bookId != bookId) throw ResponseStatusException(HttpStatus.CONFLICT, "Reservation ID already used for another book")
            return existing
        }
        val updated = jdbc.update(
            "UPDATE books SET copies = copies - 1 WHERE id = ? AND copies > 0", bookId
        )
        val result = Reservation(bookId, if (updated == 0) ReservationStatus.REJECTED else ReservationStatus.RESERVED)
        jdbc.update("UPDATE reservations SET status = ? WHERE id = ?", result.status.name, id)
        return result
    }
}
