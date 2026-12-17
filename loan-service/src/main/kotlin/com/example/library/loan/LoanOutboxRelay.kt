package com.example.library.loan

import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
@ConditionalOnProperty(name = ["loan.outbox.enabled"], havingValue = "true", matchIfMissing = true)
class LoanOutboxRelay(
    private val outbox: LoanTransactionService,
    private val loans: LoanRepository,
    private val saga: LoanSaga
) {
    @Scheduled(fixedDelayString = $$"${loan.outbox.poll-delay-ms:5000}")
    fun deliver() {
        for (id in outbox.claim()) {
            try {
                loans.findById(id).ifPresent { saga.advance(it) }
            } catch (ex: Exception) {
                log.warn("Outbox delivery failed for loan {}", id, ex)
            }
        }
    }

    companion object {
        private val log = LoggerFactory.getLogger(LoanOutboxRelay::class.java)
    }
}
