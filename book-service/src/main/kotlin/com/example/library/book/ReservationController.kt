package com.example.library.book

import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/reservations")
class ReservationController(private val reservations: ReservationService) {
    @GetMapping
    fun all(): Collection<Reservation> = reservations.all()

    @PutMapping("/{id}")
    fun reserve(@PathVariable id: UUID, @RequestBody request: ReservationRequest): Reservation =
        reservations.reserve(id, request.bookId)
}
