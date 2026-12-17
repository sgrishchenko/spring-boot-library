package com.example.library.loan

data class Reservation(val bookId: Long, val status: ReservationStatus)

enum class ReservationStatus { PROCESSING, RESERVED, REJECTED }

data class ReservationRequest(val bookId: Long)
