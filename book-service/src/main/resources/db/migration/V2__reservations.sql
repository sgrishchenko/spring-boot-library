CREATE TABLE reservations (
    id UUID PRIMARY KEY,
    book_id BIGINT NOT NULL,
    status VARCHAR(16) NOT NULL
);
