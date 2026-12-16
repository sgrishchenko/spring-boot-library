package com.example.library.loan

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Table

@Table("loans")
data class Loan(
    @Id val id: Long? = null,
    val bookId: Long,
    val title: String,
    val member: String
)

data class LoanRequest(val bookId: Long, val member: String)
