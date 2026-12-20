package com.example.library.loan

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/outbox")
class LoanOutboxController(private val outbox: LoanOutboxRepository) {
    @GetMapping
    fun all(): List<LoanOutboxEntry> = outbox.findAll().toList()
}
