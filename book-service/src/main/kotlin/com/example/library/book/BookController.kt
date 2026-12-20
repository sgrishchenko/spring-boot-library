package com.example.library.book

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
    fun all(): Collection<Book> = books.findAll().toList()

    @GetMapping("/{id}")
    fun byId(@PathVariable id: Long): Book = books.findById(id)
        .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Book $id not found") }
}
