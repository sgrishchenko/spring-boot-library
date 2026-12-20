# Outbox demo

Start the application as described in the README. Run these commands from the repository root.

This demo creates a loan while the book service is stopped, then checks that the outbox delivers it after the service restarts. Restart the book service even if you stop the demo early. Demo data remains in the databases.

Create a book with one available copy and note its ID:

```shell
docker compose exec book-db \
  psql -U books -d books \
  -c "INSERT INTO books (title, copies) VALUES ('Outbox demo', 1) RETURNING id;"
```

Stop the book service:

```shell
docker compose stop book-service
```

Create a loan, replacing `BOOK_ID` with the returned ID:

```shell
curl -sS -X POST http://localhost:8080/api/loans \
  -H 'Content-Type: application/json' \
  -d '{"bookId": BOOK_ID, "member": "demo"}' \
  -w '%{stderr}HTTP status: %{http_code}\n' | jq .
```

Expect HTTP `202` and status `PENDING`. Note the loan's `id`.

Inspect the outbox:

```shell
curl -sS http://localhost:8080/api/outbox | jq .
```

There should be an entry with the matching `loanId` and `active: true`.

Restart the book service. Do not call the manual retry endpoint:

```shell
docker compose start book-service
```

Wait for the book service to start and the outbox relay to retry. Check the loan and outbox, replacing `LOAN_ID` with the loan ID:

```shell
curl -sS http://localhost:8080/api/loans/LOAN_ID | jq .
curl -sS http://localhost:8080/api/outbox | jq .
```

Repeat the checks as needed. The loan should become `CONFIRMED` and its outbox entry should disappear. Recovery can take over 30 seconds because claimed entries are delayed before another attempt.
