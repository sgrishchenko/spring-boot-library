package com.example.library.loan

import java.util.UUID

data class Reservation(val id: UUID, val bookId: Long, val status: ReservationStatus)

enum class ReservationStatus { PROCESSING, RESERVED, REJECTED }

data class ReservationRequest(val bookId: Long)
