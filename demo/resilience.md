# Resilience demo

Start the application as described in the README. Run these commands from the repository root.

This demo creates a loan while the book service is stopped, then starts the service shortly afterward to demonstrate retries. Restart the book service even if you stop the demo early. Demo data remains in the databases.

Create a book with one available copy and note its ID:

```shell
docker compose exec book-db \
  psql -U books -d books \
  -c "INSERT INTO books (title, copies) VALUES ('Resilience demo', 1) RETURNING id;"
```

Stop the book service:

```shell
docker compose stop book-service
```

Schedule the service to restart after a short delay and create a loan. Replace `BOOK_ID` with the returned ID, then run the whole block together:

```shell
(sleep 0.4; docker compose start book-service) &
curl -sS -X POST http://localhost:8080/api/loans \
  -H 'Content-Type: application/json' \
  -d '{"bookId": BOOK_ID, "member": "demo"}' \
  -w '%{stderr}HTTP status: %{http_code}\n' | jq .
```

The loan service is configured to make up to three immediate attempts, with 200 ms between attempts for connection errors and server errors. Check the loan request trace in Jaeger at http://localhost:16686. Search for the `loan-service` trace for the request and inspect its calls to the book service. Multiple calls within that request show immediate retries.

The timing is not deterministic. Starting the container and the Spring application can take longer than the retry window. The request can therefore return `PENDING` or succeed on the first attempt instead of demonstrating a successful retry. If it is `PENDING`, the outbox may later confirm it automatically. That later delivery is separate from the immediate retries. The circuit breaker can also block calls after repeated failures.

Ensure the book service is running when finished, especially if the background command was interrupted:

```shell
docker compose start book-service
```

