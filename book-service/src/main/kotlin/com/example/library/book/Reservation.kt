package com.example.library.book

data class Reservation(val bookId: Long, val status: String)

data class ReservationRequest(val bookId: Long)
