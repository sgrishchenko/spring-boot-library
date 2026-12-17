package com.example.library.loan

import org.springframework.data.repository.CrudRepository
import org.springframework.data.jdbc.repository.query.Modifying
import org.springframework.data.jdbc.repository.query.Query

interface LoanRepository : CrudRepository<Loan, Long> {
    @Modifying
    @Query("UPDATE loans SET status = :status WHERE id = :id AND status = 'PENDING'")
    fun updatePendingStatus(id: Long, status: LoanStatus): Int
}
