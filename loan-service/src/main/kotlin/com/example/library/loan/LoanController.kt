package com.example.library.loan

import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/loans")
class LoanController(private val bookCatalog: BookCatalog) {
    private val loans = ConcurrentHashMap<Long, Loan>()
    private val ids = AtomicLong()

    @GetMapping
    fun all(): Collection<Loan> = loans.values

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun borrow(@RequestBody request: LoanRequest): Loan {
        val book = bookCatalog.findBook(request.bookId)
        if (book.copies < 1) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "No copies of ${book.title} left")
        }
        val loan = Loan(ids.incrementAndGet(), book.id, book.title, request.member)
        loans[loan.id] = loan
        log.info("Created loan {} for {}", loan.id, loan.member)
        return loan
    }

    companion object {
        private val log = LoggerFactory.getLogger(LoanController::class.java)
    }
}
