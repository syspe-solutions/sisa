CREATE TABLE medical_certificates (
    id                          UUID PRIMARY KEY,
    patient_id                  UUID NOT NULL,
    visit_id                    UUID,
    issued_by_user_id           UUID NOT NULL,
    issued_by_name              VARCHAR(255) NOT NULL,
    issued_by_license_number    VARCHAR(255) NOT NULL,
    reason                      VARCHAR(255) NOT NULL,
    cid_code                    VARCHAR(255),
    rest_days                   INTEGER NOT NULL,
    rest_start_date             DATE NOT NULL,
    issued_at                   TIMESTAMP(6) NOT NULL
);
