-- Visit flow between environments: which kind of environment a visit is queued for, and when it ended.
ALTER TABLE visits
    ADD COLUMN destination_type VARCHAR(30),
    ADD COLUMN finished_at TIMESTAMP(6);

CREATE INDEX idx_visits_destination_status ON visits (destination_type, status);

-- Clinic this installation serves. One installation per clinic, so the table holds a single row.
CREATE TABLE clinics (
    id   UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    cnpj VARCHAR(18),
    cnes VARCHAR(7)
);

CREATE UNIQUE INDEX uq_clinics_single_row ON clinics ((TRUE));

INSERT INTO clinics (id, name) VALUES (gen_random_uuid(), 'Clínica');
