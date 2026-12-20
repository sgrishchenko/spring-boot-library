package com.example.library.loan

import org.springframework.data.jdbc.repository.query.Modifying
import org.springframework.data.jdbc.repository.query.Query
import org.springframework.data.repository.CrudRepository

interface LoanOutboxRepository : CrudRepository<LoanOutboxEntry, Long> {
    @Modifying
    @Query("INSERT INTO loan_outbox (loan_id) VALUES (:loanId)")
    fun enqueue(loanId: Long): Int

    @Modifying
    @Query("UPDATE loan_outbox SET active = FALSE WHERE loan_id = :loanId")
    fun pause(loanId: Long)

    @Query(
        """
        WITH candidates AS (
            SELECT loan_id
            FROM loan_outbox
            WHERE active AND next_attempt_at <= CURRENT_TIMESTAMP
            ORDER BY next_attempt_at, loan_id
            FOR UPDATE SKIP LOCKED
            LIMIT 50
        )
        UPDATE loan_outbox SET next_attempt_at = CURRENT_TIMESTAMP + INTERVAL '30 seconds'
        WHERE loan_id IN (SELECT loan_id FROM candidates) RETURNING loan_id
        """
    )
    fun claim(): List<Long>
}
