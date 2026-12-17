package com.example.library.loan

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.bean.override.mockito.MockitoBean

@SpringBootTest(
    properties = [
        "spring.autoconfigure.exclude=org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration"
    ]
)
class LoanServiceApplicationTest {
    @MockitoBean
    private lateinit var loans: LoanRepository

    @Test
    fun `context loads`() {
    }

}
