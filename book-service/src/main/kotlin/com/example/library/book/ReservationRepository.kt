package com.example.library.book

import java.util.UUID
import org.springframework.data.jdbc.repository.query.Modifying
import org.springframework.data.jdbc.repository.query.Query
import org.springframework.data.repository.CrudRepository

interface ReservationRepository : CrudRepository<Reservation, UUID> {
    @Modifying
    @Query("INSERT INTO reservations (id, book_id, status) VALUES (:id, :bookId, :status) ON CONFLICT DO NOTHING")
    fun insertIfAbsent(id: UUID, bookId: Long, status: ReservationStatus): Int

    @Modifying
    @Query("UPDATE reservations SET status = :status WHERE id = :id")
    fun updateStatus(id: UUID, status: ReservationStatus): Int
}
