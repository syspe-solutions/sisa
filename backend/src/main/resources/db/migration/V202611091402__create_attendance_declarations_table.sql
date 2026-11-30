CREATE TABLE attendance_declarations (
    id                          UUID PRIMARY KEY,
    patient_id                  UUID NOT NULL,
    visit_id                    UUID,
    issued_by_user_id           UUID NOT NULL,
    issued_by_name              VARCHAR(255) NOT NULL,
    issued_by_license_number    VARCHAR(255) NOT NULL,
    attendance_date             DATE NOT NULL,
    attendance_start_time       TIME NOT NULL,
    attendance_end_time         TIME,
    purpose                     VARCHAR(255),
    issued_at                   TIMESTAMP(6) NOT NULL
);
