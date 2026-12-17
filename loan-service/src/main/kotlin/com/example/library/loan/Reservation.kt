package com.example.library.loan

data class Reservation(val bookId: Long, val status: String)

data class ReservationRequest(val bookId: Long)
