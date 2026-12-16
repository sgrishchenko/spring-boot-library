package com.example.library.loan

import com.example.library.loan.client.BookClient
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.web.service.registry.ImportHttpServices

@SpringBootApplication
@ImportHttpServices(group = "books", types = [BookClient::class])
class LoanServiceApplication

fun main(args: Array<String>) {
	runApplication<LoanServiceApplication>(*args)
}
