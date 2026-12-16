package com.example.library.gateway

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import java.net.URI
import kotlin.test.assertEquals

@SpringBootTest
class GatewayApplicationTests @Autowired constructor(
	private val libraryServices: LibraryServices,
) {

	@Test
	fun contextLoads() {
		assertEquals(URI("http://localhost:8081"), libraryServices.bookService)
		assertEquals(URI("http://localhost:8082"), libraryServices.loanService)
	}

}
