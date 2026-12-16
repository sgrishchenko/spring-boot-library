package com.example.library.loan

data class Loan(
    val id: Long,
    val bookId: String,
    val title: String,
    val member: String
)

data class LoanRequest(val bookId: String, val member: String)
