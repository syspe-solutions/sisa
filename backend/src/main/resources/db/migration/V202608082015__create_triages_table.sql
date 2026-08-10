CREATE TABLE triages (
    id                          UUID PRIMARY KEY,
    patient_name                VARCHAR(255),
    visit_number                VARCHAR(255),
    age                         INTEGER,
    sex                         VARCHAR(255),
    arrived_at                  TIMESTAMP(6),
    chief_complaint             VARCHAR(255),
    triage_color                VARCHAR(255) CHECK (triage_color IN ('RED', 'ORANGE', 'YELLOW', 'GREEN', 'BLUE')),
    flowchart                   VARCHAR(255),
    professional_name           VARCHAR(255),
    professional_license_number VARCHAR(255),
    classified_at               TIMESTAMP(6)
);
