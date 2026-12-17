package com.example.library.book

import org.springframework.data.repository.CrudRepository
import org.springframework.data.jdbc.repository.query.Modifying
import org.springframework.data.jdbc.repository.query.Query

interface BookRepository : CrudRepository<Book, Long> {
    @Modifying
    @Query("UPDATE books SET copies = copies - 1 WHERE id = :bookId AND copies > 0")
    fun decreaseAvailableCopies(bookId: Long): Int
}
