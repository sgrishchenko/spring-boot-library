# Spring Boot Library

A library application built with Spring Boot and Kotlin, with separate book and loan services behind an API gateway.

## Prerequisites

- JDK 25
- Docker and Docker Compose

## Build and run

Build the application JARs with the Gradle wrapper:

```bash
./gradlew build
```

Build the Docker images and start the application and its dependencies:

```bash
docker compose up --build -d
```

The API gateway is available at http://localhost:8080. Jaeger is available at http://localhost:16686.

To stop the containers:

```bash
docker compose down
```

## Reservation scenario demos

With the Compose application running, follow these walkthroughs from the repository root:

- [Reservation](demo/reservation.md)
- [Resilience](demo/resilience.md)
- [Outbox](demo/outbox.md)

The walkthroughs require Docker Compose, curl, and jq. They create demo data that remains in the databases. The resilience and outbox walkthroughs temporarily stop `book-service`. Run them sequentially and restart the service if interrupted.
