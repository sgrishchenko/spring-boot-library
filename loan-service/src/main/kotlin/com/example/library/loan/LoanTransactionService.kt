package com.example.library.loan

import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class LoanTransactionService(private val loans: LoanRepository, private val jdbc: JdbcTemplate) {
    @Transactional
    fun create(loan: Loan): Loan {
        val saved = loans.save(loan)
        jdbc.update("INSERT INTO loan_outbox (loan_id) VALUES (?)", saved.id!!)
        return saved
    }

    @Transactional
    fun complete(loan: Loan, status: LoanStatus): Loan {
        require(status != LoanStatus.PENDING)
        jdbc.update("UPDATE loans SET status = ? WHERE id = ? AND status = 'PENDING'", status.name, loan.id)
        jdbc.update("DELETE FROM loan_outbox WHERE loan_id = ?", loan.id)
        return loans.findById(loan.id!!).orElseThrow()
    }

    // Claim a bounded batch with a lease. A crashed worker's claims become eligible again.
    fun claim(): List<Long> = jdbc.queryForList(
        """WITH candidates AS (
            SELECT loan_id 
            FROM loan_outbox 
            WHERE next_attempt_at <= CURRENT_TIMESTAMP
            ORDER BY next_attempt_at, loan_id 
            FOR UPDATE SKIP LOCKED 
            LIMIT 50
        )
        UPDATE loan_outbox SET next_attempt_at = CURRENT_TIMESTAMP + INTERVAL '30 seconds'
        WHERE loan_id IN (SELECT loan_id FROM candidates) RETURNING loan_id""",
        Long::class.java
    ).map { requireNotNull(it) }
}
