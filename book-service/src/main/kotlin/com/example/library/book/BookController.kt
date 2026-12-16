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
class BookController(private val books: BookRepository) {
    @GetMapping
    fun all(): Collection<Book> {
        return books.findAll().toList()
    }

    @GetMapping("/{id}")
    fun byId(@PathVariable id: Long): Book {
        val book = books.findById(id).orElse(null)
        if (book == null) {
            log.info("Book {} not found", id)
            throw ResponseStatusException(HttpStatus.NOT_FOUND, "Book $id not found")
        }
        log.info("Found book {} with {} copies", book.title, book.copies)
        return book
    }

    companion object {
        private val log = LoggerFactory.getLogger(BookController::class.java)
    }
}
