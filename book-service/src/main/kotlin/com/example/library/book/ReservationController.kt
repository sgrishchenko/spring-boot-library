package com.example.library.book

import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/reservations")
class ReservationController(private val reservations: ReservationService) {
    @PutMapping("/{id}")
    fun reserve(@PathVariable id: UUID, @RequestBody request: ReservationRequest): Reservation =
        reservations.reserve(id, request.bookId)
}
