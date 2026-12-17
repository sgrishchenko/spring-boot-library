package com.example.library.book

import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class BookErrorHandler {
    @ExceptionHandler(ReservationIdConflictException::class)
    fun reservationIdConflict(exception: ReservationIdConflictException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, requireNotNull(exception.message))
}
