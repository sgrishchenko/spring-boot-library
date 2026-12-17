package com.example.library.loan

import java.util.UUID
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.service.annotation.GetExchange
import org.springframework.web.service.annotation.HttpExchange
import org.springframework.web.service.annotation.PutExchange

@HttpExchange
interface BookClient {
    @GetExchange("/books/{id}")
    fun getBook(@PathVariable("id") id: Long): Book

    @PutExchange("/reservations/{id}")
    fun reserve(@PathVariable("id") id: UUID, @RequestBody request: ReservationRequest): Reservation
}
