package com.example.library.loan

import java.util.Optional
import java.util.UUID
import org.junit.jupiter.api.Test
import org.mockito.Mockito.*

class LoanOutboxRelayTest {
    @Test
    fun `failure of one delivery does not prevent other claimed loans from advancing`() {
        val outbox = mock(LoanTransactionService::class.java)
        val loans = mock(LoanRepository::class.java)
        val saga = mock(LoanSaga::class.java)
        val first = Loan(1, 1, "Alice", UUID.randomUUID(), LoanStatus.PENDING)
        val second = Loan(2, 2, "Bob", UUID.randomUUID(), LoanStatus.PENDING)
        `when`(outbox.claim()).thenReturn(listOf(1L, 2L))
        `when`(loans.findById(1L)).thenReturn(Optional.of(first))
        `when`(loans.findById(2L)).thenReturn(Optional.of(second))
        `when`(saga.advance(first)).thenThrow(IllegalStateException("failed"))

        LoanOutboxRelay(outbox, loans, saga).deliver()

        verify(saga).advance(second)
    }
}
