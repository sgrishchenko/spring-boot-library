package com.example.library.book

import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException


@RestController
@RequestMapping("/books")
class BookController {
    @GetMapping
    fun all(): Collection<Book> {
        return books.values
    }

    @GetMapping("/{id}")
    fun byId(@PathVariable id: String): Book {
        val book = books[id]
        if (book == null) {
            log.info("Book {} not found", id)
            throw ResponseStatusException(HttpStatus.NOT_FOUND, "Book $id not found")
        }
        log.info("Found book {} with {} copies", book.title, book.copies)
        return book
    }

    companion object {
        private val books = mapOf(
            "1" to Book(id = "1", title = "Dune", copies = 2),
            "2" to Book(id = "2", title = "Clean Code", copies = 0),
        )

        private val log = LoggerFactory.getLogger(BookController::class.java)
    }
}