package br.com.sisa.adapters.outbound.patient;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import br.com.sisa.application.ports.out.PatientRepository;
import br.com.sisa.domain.patient.Patient;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class PatientPersistenceAdapter implements PatientRepository {

    private final PatientJpaRepository patientJpaRepository;

    @Override
    public Patient save(Patient patient) {
        PatientJpaEntity entity = PatientPersistenceMapper.toEntity(patient);
        PatientJpaEntity saved = patientJpaRepository.save(entity);
        return PatientPersistenceMapper.toDomain(saved);
    }

    @Override
    public Optional<Patient> findById(UUID id) {
        return patientJpaRepository.findById(id).map(PatientPersistenceMapper::toDomain);
    }

    @Override
    public Optional<Patient> findByCpf(String cpf) {
        return patientJpaRepository.findByCpf(cpf).map(PatientPersistenceMapper::toDomain);
    }
}
