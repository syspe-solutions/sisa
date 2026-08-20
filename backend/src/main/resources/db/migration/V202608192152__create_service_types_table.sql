CREATE TABLE service_types (
    id   UUID PRIMARY KEY,
    code VARCHAR(20) NOT NULL,
    name VARCHAR(255) NOT NULL,
    CONSTRAINT uq_service_types_code UNIQUE (code)
);

INSERT INTO service_types (id, code, name) VALUES
    (gen_random_uuid(), 'CG', 'Clínico Geral'),
    (gen_random_uuid(), 'ORT', 'Ortopedia'),
    (gen_random_uuid(), 'PREF', 'Preferencial');
