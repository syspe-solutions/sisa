-- Pre-existing rows have no visit to point to (the old identification fields
-- being dropped here were never linked to a Visit) — dev/test data only, so
-- this is a hard reset rather than a backfill.
DELETE FROM triages;

ALTER TABLE triages
    ADD COLUMN visit_id UUID NOT NULL REFERENCES visits (id),
    DROP COLUMN patient_name,
    DROP COLUMN visit_number,
    DROP COLUMN age,
    DROP COLUMN sex,
    DROP COLUMN arrived_at;
