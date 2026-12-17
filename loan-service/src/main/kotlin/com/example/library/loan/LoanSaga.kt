package com.example.library.loan

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClientException
import io.github.resilience4j.circuitbreaker.CallNotPermittedException
import java.util.UUID

@Service
class LoanSaga(private val loans: LoanRepository, private val catalog: BookCatalog) {
    fun start(request: LoanRequest): Loan {
        val pending = loans.save(
            Loan(
                bookId = request.bookId,
                member = request.member,
                reservationId = UUID.randomUUID(),
                status = LoanStatus.PENDING
            )
        )
        return advance(pending)
    }

    fun advance(loan: Loan): Loan {
        if (loan.status != LoanStatus.PENDING) return loan
        val result = try {
            catalog.reserve(loan.reservationId, loan.bookId)
        } catch (ex: RestClientException) {
            log.warn("Reservation outcome unknown for loan {}: {}", loan.id, ex.message)
            return loan
        } catch (ex: CallNotPermittedException) {
            log.warn("Reservation postponed for loan {}: {}", loan.id, ex.message)
            return loan
        }
        
        check(result.bookId == loan.bookId)
        check(result.status != ReservationStatus.PROCESSING)
        
        return when (result.status) {
            ReservationStatus.RESERVED -> loans.save(loan.copy(status = LoanStatus.CONFIRMED))
            ReservationStatus.REJECTED -> loans.save(loan.copy(status = LoanStatus.REJECTED))
        }
    }

    companion object {
        private val log = LoggerFactory.getLogger(LoanSaga::class.java)
    }
}
