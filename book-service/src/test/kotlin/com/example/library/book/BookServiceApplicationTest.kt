package com.example.library.book

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.bean.override.mockito.MockitoBean

@SpringBootTest(
    properties = [
        "spring.autoconfigure.exclude=org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration"
    ]
)
class BookServiceApplicationTest {
    @MockitoBean
    private lateinit var books: BookRepository

    @MockitoBean
    private lateinit var reservations: ReservationService

    @Test
    fun `context loads`() {
    }

}
