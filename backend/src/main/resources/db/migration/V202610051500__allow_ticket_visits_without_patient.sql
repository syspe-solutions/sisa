-- A ticket taken at the totem exists before the patient is registered at reception.
ALTER TABLE visits ALTER COLUMN patient_id DROP NOT NULL;
