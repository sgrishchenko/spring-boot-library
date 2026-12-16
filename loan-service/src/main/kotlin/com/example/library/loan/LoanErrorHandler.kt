package com.example.library.loan

import io.github.resilience4j.circuitbreaker.CallNotPermittedException
import org.slf4j.LoggerFactory
import org.springframework.core.NestedExceptionUtils
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.client.HttpClientErrorException
import org.springframework.web.client.HttpServerErrorException
import org.springframework.web.client.ResourceAccessException

@RestControllerAdvice
class LoanErrorHandler {
    @ExceptionHandler(HttpClientErrorException.NotFound::class)
    fun bookNotFound(): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Book not found")

    @ExceptionHandler(
        ResourceAccessException::class,
        HttpServerErrorException::class,
        CallNotPermittedException::class,
    )
    fun bookServiceDown(exception: Exception): ProblemDetail {
        log.warn("book-service unavailable: {}", NestedExceptionUtils.getMostSpecificCause(exception).toString())
        return ProblemDetail.forStatusAndDetail(
            HttpStatus.SERVICE_UNAVAILABLE,
            "Book service is not available, try again later"
        )
    }

    companion object {
        private val log = LoggerFactory.getLogger(LoanErrorHandler::class.java)
    }
}
