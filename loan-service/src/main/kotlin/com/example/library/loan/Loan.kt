package com.example.library.loan

import java.util.UUID
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Table

@Table("loans")
data class Loan(
    @Id val id: Long? = null,
    val bookId: Long,
    val member: String,
    val reservationId: UUID,
    val status: LoanStatus
)

enum class LoanStatus { PENDING, CONFIRMED, REJECTED }

data class LoanRequest(val bookId: Long, val member: String)
