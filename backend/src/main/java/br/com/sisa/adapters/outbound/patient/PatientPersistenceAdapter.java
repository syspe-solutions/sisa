package br.com.sisa.adapters.outbound.patient;

import java.util.Optional;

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
    public Optional<Patient> findByCpf(String cpf) {
        return patientJpaRepository.findByCpf(cpf).map(PatientPersistenceMapper::toDomain);
    }
}
