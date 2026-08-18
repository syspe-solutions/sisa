CREATE TABLE hierarchies (
    id   UUID PRIMARY KEY,
    name VARCHAR(255),
    slug VARCHAR(255)
);

ALTER TABLE roles
    DROP COLUMN hiearchy_id,
    ADD COLUMN hierarchy_id UUID REFERENCES hierarchies (id);
