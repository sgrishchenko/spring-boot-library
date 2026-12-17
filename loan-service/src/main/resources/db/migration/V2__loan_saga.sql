ALTER TABLE loans ADD COLUMN reservation_id UUID;
DELETE FROM loans WHERE reservation_id IS NULL;
ALTER TABLE loans ALTER COLUMN reservation_id SET NOT NULL;
ALTER TABLE loans ADD COLUMN status VARCHAR(16) NOT NULL;
CREATE UNIQUE INDEX loans_reservation_id_unique ON loans (reservation_id);
