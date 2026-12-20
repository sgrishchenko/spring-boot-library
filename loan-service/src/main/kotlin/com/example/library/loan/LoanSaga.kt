package com.example.library.loan

import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.client.HttpClientErrorException
import org.springframework.web.client.RestClientException
import io.github.resilience4j.circuitbreaker.CallNotPermittedException
import java.util.UUID

@Service
class LoanSaga(private val outbox: LoanTransactionService, private val catalog: BookCatalog) {
    fun start(request: LoanRequest): Loan {
        val pending = outbox.create(
            Loan(
                bookId = request.bookId,
                member = request.member,
                reservationId = UUID.randomUUID(),
                status = LoanStatus.PENDING
            )
        )
        log.info("Loan created: loanId={}, bookId={}, reservationId={}, status={}", pending.id, pending.bookId, pending.reservationId, pending.status)
        return advance(pending)
    }

    fun advance(loan: Loan): Loan {
        if (loan.status != LoanStatus.PENDING) {
            log.debug("Skipping completed loan: loanId={}, status={}", loan.id, loan.status)
            return loan
        }
        
        val result = try {
            catalog.reserve(loan.reservationId, loan.bookId)
        } catch (ex: HttpClientErrorException.Conflict) {
            log.warn("Reservation ID conflict: loanId={}, bookId={}, reservationId={}", loan.id, loan.bookId, loan.reservationId)
            return complete(loan, LoanStatus.REJECTED)
        } catch (ex: HttpClientErrorException) {
            if (ex.statusCode == HttpStatus.REQUEST_TIMEOUT || ex.statusCode == HttpStatus.TOO_MANY_REQUESTS) {
                log.warn("Reservation postponed: loanId={}, reservationId={}, httpStatus={}", loan.id, loan.reservationId, ex.statusCode.value())
                return loan
            }
            outbox.pause(loan)
            log.warn("Automatic reservation delivery paused: loanId={}, reservationId={}, httpStatus={}", loan.id, loan.reservationId, ex.statusCode.value())
            return loan
        } catch (ex: RestClientException) {
            log.warn("Reservation outcome unknown: loanId={}, reservationId={}, errorType={}", loan.id, loan.reservationId, ex.javaClass.simpleName)
            return loan
        } catch (ex: CallNotPermittedException) {
            log.warn("Reservation postponed because circuit breaker is open: loanId={}, reservationId={}", loan.id, loan.reservationId)
            return loan
        }
        
        check(result.bookId == loan.bookId)
        check(result.status != ReservationStatus.PROCESSING)
        
        return when (result.status) {
            ReservationStatus.RESERVED -> complete(loan, LoanStatus.CONFIRMED)
            ReservationStatus.REJECTED -> complete(loan, LoanStatus.REJECTED)
        }
    }

    private fun complete(loan: Loan, status: LoanStatus): Loan {
        val result = outbox.complete(loan, status)
        log.info("Loan completion processed: loanId={}, bookId={}, reservationId={}, status={}", result.id, result.bookId, result.reservationId, result.status)
        return result
    }

    companion object {
        private val log = LoggerFactory.getLogger(LoanSaga::class.java)
    }
}
