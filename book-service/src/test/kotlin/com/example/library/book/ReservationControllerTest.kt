package com.example.library.book

import java.util.UUID
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.Mockito.`when`
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.assertj.MockMvcTester

@WebMvcTest(ReservationController::class)
class ReservationControllerTest @Autowired constructor(private val mvc: MockMvcTester) {
    @MockitoBean
    private lateinit var reservations: ReservationService

    @Test
    fun `list reservations`() {
        val id = UUID.fromString("a6da62d5-51bd-4eb9-837d-d935e27b1b19")
        `when`(reservations.all()).thenReturn(listOf(Reservation(id, 1L, ReservationStatus.RESERVED)))

        assertThat(mvc.get().uri("/reservations"))
            .hasStatusOk()
            .bodyJson()
            .isStrictlyEqualTo("""[{"id":"$id","bookId":1,"status":"RESERVED"}]""")
    }

    @Test
    fun `reservation response includes id`() {
        val id = UUID.fromString("a6da62d5-51bd-4eb9-837d-d935e27b1b19")
        `when`(reservations.reserve(id, 1L)).thenReturn(Reservation(id, 1L, ReservationStatus.RESERVED))

        assertThat(mvc.put().uri("/reservations/$id").contentType(MediaType.APPLICATION_JSON).content("""{"bookId":1}"""))
            .hasStatusOk()
            .bodyJson()
            .isStrictlyEqualTo("""{"id":"$id","bookId":1,"status":"RESERVED"}""")
    }

    @Test
    fun `reusing a reservation id for another book returns conflict`() {
        val id = UUID.randomUUID()
        `when`(reservations.reserve(id, 2L)).thenThrow(ReservationIdConflictException())

        assertThat(mvc.put().uri("/reservations/$id").contentType(MediaType.APPLICATION_JSON).content("""{"bookId":2}"""))
            .hasStatus(409)
            .bodyJson()
            .isLenientlyEqualTo("""{"status":409,"detail":"Reservation ID already used for another book"}""")
    }
}
