package br.com.sisa.application.ports.out;

import java.util.Optional;

import br.com.sisa.domain.patient.Patient;

public interface PatientRepository {

    Patient save(Patient patient);

    Optional<Patient> findByCpf(String cpf);
}
