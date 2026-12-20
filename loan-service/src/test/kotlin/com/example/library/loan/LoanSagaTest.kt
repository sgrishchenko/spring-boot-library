package com.example.library.loan

import java.util.UUID
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.*
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.web.client.HttpClientErrorException
import org.springframework.web.client.ResourceAccessException

class LoanSagaTest {
    @ParameterizedTest
    @EnumSource(value = HttpStatus::class, names = ["REQUEST_TIMEOUT", "TOO_MANY_REQUESTS"])
    fun `retryable client error leaves automatic delivery active`(status: HttpStatus) {
        val outbox = mock(LoanTransactionService::class.java)
        val catalog = mock(BookCatalog::class.java)
        val saga = LoanSaga(outbox, catalog)
        val pending = Loan(10, 1, "Alice", UUID.randomUUID(), LoanStatus.PENDING)
        `when`(catalog.reserve(pending.reservationId, pending.bookId)).thenThrow(
            HttpClientErrorException.create(status, status.reasonPhrase, HttpHeaders.EMPTY, null, null)
        )

        assertThat(saga.advance(pending)).isEqualTo(pending)
        verifyNoInteractions(outbox)
    }

    @Test
    fun `retry after an ambiguous failure reuses the reservation id`() {
        val outbox = mock(LoanTransactionService::class.java)
        val catalog = mock(BookCatalog::class.java)
        val saga = LoanSaga(outbox, catalog)
        val reservationId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000")
        val pending = Loan(10, 1, "Alice", reservationId, LoanStatus.PENDING)
        `when`(catalog.reserve(reservationId, 1)).thenThrow(ResourceAccessException("timeout"))
            .thenReturn(Reservation(reservationId, 1, ReservationStatus.RESERVED))
        `when`(outbox.complete(pending, LoanStatus.CONFIRMED)).thenReturn(pending.copy(status = LoanStatus.CONFIRMED))

        assertThat(saga.advance(pending)).isEqualTo(pending)
        assertThat(saga.advance(pending)).isEqualTo(pending.copy(status = LoanStatus.CONFIRMED))
        verify(catalog, times(2)).reserve(reservationId, 1)
    }
}
