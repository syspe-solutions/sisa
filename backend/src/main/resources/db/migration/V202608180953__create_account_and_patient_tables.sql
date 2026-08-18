CREATE TABLE sectors (
    id   UUID PRIMARY KEY,
    name VARCHAR(255),
    slug VARCHAR(255)
);

CREATE TABLE roles (
    id          UUID PRIMARY KEY,
    sector_id   UUID REFERENCES sectors (id),
    hiearchy_id VARCHAR(255)
);

CREATE TABLE users (
    id       UUID PRIMARY KEY,
    cpf      VARCHAR(255),
    password VARCHAR(255),
    name     VARCHAR(255)
);

CREATE TABLE patients (
    id           UUID PRIMARY KEY,
    cpf          VARCHAR(255),
    patient_name VARCHAR(255),
    age          INTEGER,
    sex          VARCHAR(255)
);
