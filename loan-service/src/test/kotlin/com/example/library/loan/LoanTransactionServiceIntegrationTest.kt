package com.example.library.loan

import java.util.UUID
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.transaction.support.TransactionTemplate
import org.testcontainers.postgresql.PostgreSQLContainer

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, properties = ["loan.outbox.enabled=false"])
@Import(LoanTransactionServiceIntegrationTest.PostgresConfiguration::class)
class LoanTransactionServiceIntegrationTest @Autowired constructor(
    private val service: LoanTransactionService,
    private val loans: LoanRepository,
    private val outbox: LoanOutboxRepository,
    private val transaction: TransactionTemplate
) {
    @BeforeEach
    fun clean() {
        outbox.deleteAll()
        loans.deleteAll()
    }

    @Test
    fun `claim leases commands and completion removes them`() {
        val loan = service.create(pendingLoan())
        val id = requireNotNull(loan.id)

        assertThat(outbox.findById(id)).isPresent
        assertThat(service.claim()).containsExactly(id)
        assertThat(service.claim()).isEmpty()
        assertThat(service.complete(loan, LoanStatus.CONFIRMED).status).isEqualTo(LoanStatus.CONFIRMED)
        assertThat(outbox.findById(id)).isEmpty
        assertThat(loans.findById(id).orElseThrow().status).isEqualTo(LoanStatus.CONFIRMED)
    }

    @Test
    fun `pausing keeps the loan pending and excludes its outbox entry from claims`() {
        val loan = service.create(pendingLoan())
        val id = requireNotNull(loan.id)
        val activeId = requireNotNull(service.create(pendingLoan()).id)

        assertThat(outbox.findById(id).orElseThrow().active).isTrue()
        service.pause(loan)

        assertThat(outbox.findById(id).orElseThrow().active).isFalse()
        assertThat(loans.findById(id)).contains(loan)
        assertThat(service.claim()).containsExactly(activeId)
    }

    @Test
    fun `loan and outbox entry roll back together`() {
        transaction.executeWithoutResult { status ->
            val loan = service.create(pendingLoan())
            assertThat(outbox.findById(requireNotNull(loan.id))).isPresent
            status.setRollbackOnly()
        }

        assertThat(loans.count()).isZero()
        assertThat(outbox.count()).isZero()
    }

    private fun pendingLoan() = Loan(bookId = 1, member = "Alice", reservationId = UUID.randomUUID(), status = LoanStatus.PENDING)

    @TestConfiguration(proxyBeanMethods = false)
    class PostgresConfiguration {
        @Bean
        @ServiceConnection
        fun postgres() = PostgreSQLContainer("postgres:18")
    }
}
