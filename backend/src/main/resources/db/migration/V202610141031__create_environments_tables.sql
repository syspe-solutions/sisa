-- Physical places where care happens (reception desk, consultation room, collection room, ...).
CREATE TABLE environments (
    id     UUID PRIMARY KEY,
    name   VARCHAR(255) NOT NULL,
    type   VARCHAR(30)  NOT NULL,
    active BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE UNIQUE INDEX uq_environments_name ON environments (LOWER(name));

-- Which service types an environment attends. An environment without rows attends any of them.
CREATE TABLE environment_service_types (
    environment_id  UUID NOT NULL REFERENCES environments (id) ON DELETE CASCADE,
    service_type_id UUID NOT NULL REFERENCES service_types (id) ON DELETE CASCADE,
    PRIMARY KEY (environment_id, service_type_id)
);

-- Where the visit was called to; null for calls made before environments existed.
ALTER TABLE visits
    ADD COLUMN called_environment_id UUID REFERENCES environments (id);
