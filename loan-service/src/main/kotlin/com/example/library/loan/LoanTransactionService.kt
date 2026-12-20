package com.example.library.loan

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class LoanTransactionService(private val loans: LoanRepository, private val outbox: LoanOutboxRepository) {
    @Transactional
    fun create(loan: Loan): Loan {
        val saved = loans.save(loan)
        outbox.enqueue(requireNotNull(saved.id))
        return saved
    }

    @Transactional
    fun complete(loan: Loan, status: LoanStatus): Loan {
        require(status != LoanStatus.PENDING)
        val id = requireNotNull(loan.id)
        loans.updatePendingStatus(id, status)
        outbox.deleteById(id)
        return loans.findById(id).orElseThrow()
    }

    fun pause(loan: Loan) = outbox.pause(requireNotNull(loan.id))

    fun claim(): List<Long> = outbox.claim()
}
