-- Accounts authenticate through Auth0; the local password column was never used.
ALTER TABLE users
    DROP COLUMN password,
    ADD COLUMN license_number VARCHAR(50),
    ADD COLUMN active BOOLEAN NOT NULL DEFAULT TRUE;

CREATE UNIQUE INDEX users_cpf_key ON users (cpf) WHERE cpf IS NOT NULL;

-- RBAC catalog. A role is a sector and/or a hierarchy; the slugs become the authorities
-- checked by the API (see SecurityConfig).
INSERT INTO sectors (id, name, slug) VALUES
    (gen_random_uuid(), 'Recepção', 'recepcao'),
    (gen_random_uuid(), 'Enfermagem', 'enfermagem'),
    (gen_random_uuid(), 'Medicina', 'medicina');

INSERT INTO hierarchies (id, name, slug) VALUES
    (gen_random_uuid(), 'Administrador', 'admin');

INSERT INTO roles (id, sector_id, hierarchy_id)
SELECT gen_random_uuid(), id, NULL FROM sectors;

INSERT INTO roles (id, sector_id, hierarchy_id)
SELECT gen_random_uuid(), NULL, id FROM hierarchies WHERE slug = 'admin';
