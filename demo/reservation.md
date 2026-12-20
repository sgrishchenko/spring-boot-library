# Reservation demo

Start the application as described in the README. Run these commands from the repository root.

This demo reserves the only available copy of a book, then attempts another loan while it is out of stock. Demo data remains in the databases.

Create a book with one available copy and note its ID:

```shell
docker compose exec book-db \
  psql -U books -d books \
  -c "INSERT INTO books (title, copies) VALUES ('Reservation demo', 1) RETURNING id;"
```

Create a loan, replacing `BOOK_ID` with the returned ID:

```shell
curl -sS -X POST http://localhost:8080/api/loans \
  -H 'Content-Type: application/json' \
  -d '{"bookId": BOOK_ID, "member": "demo"}' \
  -w '%{stderr}HTTP status: %{http_code}\n' | jq .
```

Expect HTTP `201` and status `CONFIRMED`. Note the loan's `id` and `reservationId`.

Check the book and reservations, replacing `BOOK_ID` with the book ID:

```shell
curl -sS http://localhost:8080/api/books/BOOK_ID | jq .
curl -sS http://localhost:8080/api/reservations | jq .
```

The book should have `copies: 0`, and the reservation with the matching `reservationId` should have status `RESERVED`.

Try to borrow the same book again, replacing `BOOK_ID` with the book ID:

```shell
curl -sS -X POST http://localhost:8080/api/loans \
  -H 'Content-Type: application/json' \
  -d '{"bookId": BOOK_ID, "member": "another member"}' \
  -w '%{stderr}HTTP status: %{http_code}\n' | jq .
```

Expect HTTP `409` and status `REJECTED`. The book has no available copies, so the second loan cannot be confirmed.
