package br.com.sisa.testsupport;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.sisa.application.common.PageResult;
import br.com.sisa.application.ports.out.PatientRepository;
import br.com.sisa.domain.patient.Patient;

public class InMemoryPatientRepository implements PatientRepository {

    private final List<Patient> patients = new ArrayList<>();

    @Override
    public Patient save(Patient patient) {
        patients.removeIf(existing -> existing.getId().equals(patient.getId()));
        patients.add(patient);
        return patient;
    }

    @Override
    public Optional<Patient> findById(UUID id) {
        return patients.stream().filter(patient -> patient.getId().equals(id)).findFirst();
    }

    @Override
    public PageResult<Patient> search(String query, int page, int size) {
        return new PageResult<>(List.copyOf(patients), page, size, patients.size());
    }

    @Override
    public Optional<Patient> findByCpf(String cpf) {
        return patients.stream().filter(patient -> patient.getCpf().equals(cpf)).findFirst();
    }
}
