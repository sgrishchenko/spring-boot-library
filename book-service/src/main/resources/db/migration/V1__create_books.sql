CREATE TABLE books (
    id BIGINT PRIMARY KEY,
    title TEXT NOT NULL,
    copies INTEGER NOT NULL CHECK (copies >= 0)
);

INSERT INTO books (id, title, copies) VALUES
    (1, 'Dune', 2),
    (2, 'Clean Code', 0);
