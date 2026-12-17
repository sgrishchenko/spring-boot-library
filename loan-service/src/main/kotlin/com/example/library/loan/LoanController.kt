package com.example.library.loan

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/loans")
class LoanController(private val saga: LoanSaga, private val loans: LoanRepository) {
    @GetMapping
    fun all(): Collection<Loan> = loans.findAll().toList()

    @GetMapping("/{id}")
    fun byId(@PathVariable id: Long): Loan = loans.findById(id)
        .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Loan $id not found") }

    @PostMapping
    fun borrow(@RequestBody request: LoanRequest): ResponseEntity<Loan> = response(saga.start(request))

    @PostMapping("/{id}/retry")
    fun retry(@PathVariable id: Long): ResponseEntity<Loan> = response(saga.advance(byId(id)))

    private fun response(loan: Loan): ResponseEntity<Loan> = ResponseEntity
        .status(when (loan.status) {
            LoanStatus.PENDING -> HttpStatus.ACCEPTED
            LoanStatus.REJECTED -> HttpStatus.CONFLICT
            LoanStatus.CONFIRMED -> HttpStatus.CREATED
        })
        .body(loan)
}
