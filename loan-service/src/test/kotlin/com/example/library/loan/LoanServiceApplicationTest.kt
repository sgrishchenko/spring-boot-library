package com.example.library.loan

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.bean.override.mockito.MockitoBean

@SpringBootTest(
    properties = [
        "spring.autoconfigure.exclude=org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration",
        "loan.outbox.enabled=false"
    ]
)
class LoanServiceApplicationTest {
    @MockitoBean
    private lateinit var loans: LoanRepository
    
    @MockitoBean
    private lateinit var outbox: LoanTransactionService

    @MockitoBean
    private lateinit var outboxRepository: LoanOutboxRepository

    @Test
    fun `context loads`() {
    }

}
