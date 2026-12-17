package com.example.library.loan

import java.util.UUID
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.*
import org.springframework.web.client.ResourceAccessException

class LoanSagaTest {
    @Test
    fun `retry after an ambiguous failure reuses the reservation id`() {
        val loans = mock(LoanRepository::class.java)
        val catalog = mock(BookCatalog::class.java)
        val saga = LoanSaga(loans, catalog)
        val reservationId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000")
        val pending = Loan(10, 1, "Alice", reservationId, LoanStatus.PENDING)
        `when`(catalog.reserve(reservationId, 1)).thenThrow(ResourceAccessException("timeout"))
            .thenReturn(Reservation(reservationId, 1, ReservationStatus.RESERVED))
        `when`(loans.save(any(Loan::class.java))).thenAnswer { it.getArgument<Loan>(0) }

        assertThat(saga.advance(pending)).isEqualTo(pending)
        assertThat(saga.advance(pending)).isEqualTo(pending.copy(status = LoanStatus.CONFIRMED))
        verify(catalog, times(2)).reserve(reservationId, 1)
    }
}
