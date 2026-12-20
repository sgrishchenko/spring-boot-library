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
        return advance(pending)
    }

    fun advance(loan: Loan): Loan {
        if (loan.status != LoanStatus.PENDING) return loan
        val result = try {
            catalog.reserve(loan.reservationId, loan.bookId)
        } catch (ex: HttpClientErrorException.Conflict) {
            log.warn("Reservation ID conflict for loan {}: {}", loan.id, loan.reservationId)
            return outbox.complete(loan, LoanStatus.REJECTED)
        } catch (ex: HttpClientErrorException) {
            if (ex.statusCode == HttpStatus.REQUEST_TIMEOUT || ex.statusCode == HttpStatus.TOO_MANY_REQUESTS) {
                log.warn("Reservation postponed for loan {}: {}", loan.id, ex.statusCode)
                return loan
            }
            outbox.pause(loan)
            log.warn("Automatic reservation delivery paused for loan {}: {}", loan.id, ex.statusCode)
            return loan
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
            ReservationStatus.RESERVED -> outbox.complete(loan, LoanStatus.CONFIRMED)
            ReservationStatus.REJECTED -> outbox.complete(loan, LoanStatus.REJECTED)
        }
    }

    companion object {
        private val log = LoggerFactory.getLogger(LoanSaga::class.java)
    }
}
