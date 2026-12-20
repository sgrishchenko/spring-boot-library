package com.example.library.loan

import java.time.Instant
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Table

@Table("loan_outbox")
data class LoanOutboxEntry(
    @Id val loanId: Long,
    val nextAttemptAt: Instant,
    val active: Boolean,
)
