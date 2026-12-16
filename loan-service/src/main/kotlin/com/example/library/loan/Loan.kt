package com.example.library.loan

data class Loan(
    val id: Long,
    val bookId: Long,
    val title: String,
    val member: String
)

data class LoanRequest(val bookId: Long, val member: String)
