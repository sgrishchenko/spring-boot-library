package com.example.library.book

import java.util.UUID
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.testcontainers.postgresql.PostgreSQLContainer

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Import(ReservationServiceIntegrationTest.PostgresConfiguration::class)
class ReservationServiceIntegrationTest @Autowired constructor(
    private val service: ReservationService,
    private val books: BookRepository,
    private val reservations: ReservationRepository,
) {
    @Test
    fun `a different reservation is rejected after the last copy is reserved`() {
        val bookId = requireNotNull(books.save(Book(title = "Last copy", copies = 1)).id)
        val firstId = UUID.randomUUID()
        val secondId = UUID.randomUUID()

        val first = service.reserve(firstId, bookId)
        val second = service.reserve(secondId, bookId)

        assertThat(first.status).isEqualTo(ReservationStatus.RESERVED)
        assertThat(second.status).isEqualTo(ReservationStatus.REJECTED)
        assertThat(books.findById(bookId).orElseThrow().copies).isZero()
        assertThat(reservations.findAllById(listOf(firstId, secondId)))
            .containsExactlyInAnyOrder(first, second)
    }

    @Test
    fun `retry after a committed reservation returns the original result without consuming another copy`() {
        val bookId = requireNotNull(books.save(Book(title = "Retried reservation", copies = 2)).id)
        val reservationId = UUID.randomUUID()

        val original = service.reserve(reservationId, bookId)
        val retry = service.reserve(reservationId, bookId)

        assertThat(original.status).isEqualTo(ReservationStatus.RESERVED)
        assertThat(retry).isEqualTo(original)
        assertThat(books.findById(bookId).orElseThrow().copies).isEqualTo(1)
        assertThat(reservations.findById(reservationId)).contains(original)
    }

    @Test
    fun `reusing a reservation id for another book throws a domain conflict`() {
        val firstBookId = requireNotNull(books.save(Book(title = "First book", copies = 1)).id)
        val secondBookId = requireNotNull(books.save(Book(title = "Second book", copies = 1)).id)
        val reservationId = UUID.randomUUID()
        service.reserve(reservationId, firstBookId)

        assertThatThrownBy { service.reserve(reservationId, secondBookId) }
            .isInstanceOf(ReservationIdConflictException::class.java)
        assertThat(books.findById(secondBookId).orElseThrow().copies).isEqualTo(1)
    }

    @TestConfiguration(proxyBeanMethods = false)
    class PostgresConfiguration {
        @Bean
        @ServiceConnection
        fun postgres() = PostgreSQLContainer("postgres:18")
    }
}
