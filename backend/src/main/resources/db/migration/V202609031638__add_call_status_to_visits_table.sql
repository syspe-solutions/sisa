ALTER TABLE visits
    ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'WAITING',
    ADD COLUMN called_at TIMESTAMP(6);

CREATE INDEX idx_visits_service_type_status ON visits (service_type_id, status);
