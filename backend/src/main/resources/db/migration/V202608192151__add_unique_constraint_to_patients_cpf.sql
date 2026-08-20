ALTER TABLE patients
    ADD CONSTRAINT uq_patients_cpf UNIQUE (cpf);
