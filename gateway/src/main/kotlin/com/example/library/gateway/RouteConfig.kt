package com.example.library.gateway

import org.slf4j.LoggerFactory
import org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.stripPrefix
import org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.uri
import org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.function.RequestPredicates.GET
import org.springframework.web.servlet.function.RequestPredicates.path
import org.springframework.web.servlet.function.RouterFunction
import org.springframework.web.servlet.function.ServerRequest
import org.springframework.web.servlet.function.ServerResponse
import java.util.function.Function

@Configuration
class RouteConfig {
    @Bean
    fun libraryRoutes(services: LibraryServices): RouterFunction<ServerResponse> {
        val booksRoute = route("books")
            .route(path("/api/books/**"), http())
            .before(logRoute("books"))
            .before(uri(services.bookService))
            .before(stripPrefix(1))
            .build()

        val loansRoute = route("loans")
            .route(path("/api/loans/**"), http())
            .before(logRoute("loans"))
            .before(uri(services.loanService))
            .before(stripPrefix(1))
            .build()

        val outboxRoute = route("outbox")
            .route(GET("/api/outbox"), http())
            .before(logRoute("outbox"))
            .before(uri(services.loanService))
            .before(stripPrefix(1))
            .build()

        val reservationsRoute = route("reservations")
            .route(GET("/api/reservations"), http())
            .before(logRoute("reservations"))
            .before(uri(services.bookService))
            .before(stripPrefix(1))
            .build()

        return booksRoute
            .and(loansRoute)
            .and(outboxRoute)
            .and(reservationsRoute)
    }

    private fun logRoute(routeId: String): (ServerRequest) -> ServerRequest = { request ->
        log.info("Route {}: {} {}", routeId, request.method(), request.path())
        request
    }

    companion object {
        private val log = LoggerFactory.getLogger(RouteConfig::class.java)
    }
}
