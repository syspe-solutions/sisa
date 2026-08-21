package br.com.sisa.application.ports.out;

import java.util.Optional;
import java.util.UUID;

import br.com.sisa.domain.patient.Patient;

public interface PatientRepository {

    Patient save(Patient patient);

    Optional<Patient> findById(UUID id);

    Optional<Patient> findByCpf(String cpf);
}
