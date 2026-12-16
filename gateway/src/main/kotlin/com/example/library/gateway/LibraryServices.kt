package com.example.library.gateway

import java.net.URI
import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("library")
data class LibraryServices(
    val bookService: URI,
    val loanService: URI,
)
