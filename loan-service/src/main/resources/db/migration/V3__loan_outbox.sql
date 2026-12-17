CREATE TABLE loan_outbox (
    loan_id BIGINT PRIMARY KEY REFERENCES loans (id) ON DELETE CASCADE,
    next_attempt_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX loan_outbox_next_attempt_idx ON loan_outbox (next_attempt_at, loan_id);

-- Preserve recovery for loans created before the outbox was introduced.
INSERT INTO loan_outbox (loan_id) SELECT id FROM loans WHERE status = 'PENDING';
