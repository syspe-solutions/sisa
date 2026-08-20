CREATE TABLE visits (
    id              UUID PRIMARY KEY,
    patient_id      UUID NOT NULL REFERENCES patients (id),
    service_type_id UUID NOT NULL REFERENCES service_types (id),
    call_code       VARCHAR(20) NOT NULL,
    arrived_at      TIMESTAMP(6) NOT NULL
);

CREATE UNIQUE INDEX uq_visits_call_code_per_day
    ON visits (service_type_id, call_code, (date(arrived_at)));
