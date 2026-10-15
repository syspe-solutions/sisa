-- Journey of each visit: one row per step (ticket, check-in, call, attendance, forward, finish).
CREATE TABLE visit_movements (
    id               UUID PRIMARY KEY,
    visit_id         UUID         NOT NULL REFERENCES visits (id),
    type             VARCHAR(30)  NOT NULL,
    occurred_at      TIMESTAMP(6) NOT NULL,
    environment_id   UUID REFERENCES environments (id),
    destination_type VARCHAR(30)
);

CREATE INDEX idx_visit_movements_visit ON visit_movements (visit_id, occurred_at);

-- Visits that already exist get the steps we can still infer from their columns.
INSERT INTO visit_movements (id, visit_id, type, occurred_at)
SELECT gen_random_uuid(), id,
       CASE WHEN patient_id IS NULL THEN 'TICKET_ISSUED' ELSE 'CHECKED_IN' END,
       arrived_at
FROM visits;

INSERT INTO visit_movements (id, visit_id, type, occurred_at, environment_id)
SELECT gen_random_uuid(), id, 'CALLED', called_at, called_environment_id
FROM visits
WHERE called_at IS NOT NULL;
