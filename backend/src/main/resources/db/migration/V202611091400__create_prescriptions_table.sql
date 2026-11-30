CREATE TABLE prescriptions (
    id                          UUID PRIMARY KEY,
    patient_id                  UUID NOT NULL,
    visit_id                    UUID,
    issued_by_user_id           UUID NOT NULL,
    issued_by_name              VARCHAR(255) NOT NULL,
    issued_by_license_number    VARCHAR(255) NOT NULL,
    medications                 JSONB NOT NULL,
    instructions                TEXT,
    issued_at                   TIMESTAMP(6) NOT NULL
);
