package com.example.library.loan

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.web.service.registry.ImportHttpServices
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
@ImportHttpServices(group = "books", types = [BookClient::class])
class LoanServiceApplication

fun main(args: Array<String>) {
	runApplication<LoanServiceApplication>(*args)
}
