package br.com.sisa.adapters.outbound.patient;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import br.com.sisa.application.common.PageResult;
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

    @Override
    public PageResult<Patient> search(String query, int page, int size) {
        String digits = query.replaceAll("\\D", "");
        Page<PatientJpaEntity> result = patientJpaRepository.search(
                "%" + query.toLowerCase() + "%", digits, "%" + digits + "%", PageRequest.of(page, size));
        return new PageResult<>(
                result.getContent().stream().map(PatientPersistenceMapper::toDomain).toList(),
                page, size, result.getTotalElements());
    }
}
