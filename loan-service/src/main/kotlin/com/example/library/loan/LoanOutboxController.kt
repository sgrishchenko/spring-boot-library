package com.example.library.loan

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class LoanOutboxController(private val outbox: LoanOutboxRepository) {
    @GetMapping("/outbox")
    fun all(): List<LoanOutboxEntry> = outbox.findAll().toList()
}
