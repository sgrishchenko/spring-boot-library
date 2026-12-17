package com.example.library.book

import java.util.UUID
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Table

@Table("reservations")
data class Reservation(
    @Id val id: UUID,
    val bookId: Long,
    val status: ReservationStatus,
)

enum class ReservationStatus { PROCESSING, RESERVED, REJECTED }

class ReservationIdConflictException : RuntimeException("Reservation ID already used for another book")

data class ReservationRequest(val bookId: Long)
