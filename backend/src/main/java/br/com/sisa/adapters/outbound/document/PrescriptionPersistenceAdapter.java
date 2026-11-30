package br.com.sisa.adapters.outbound.document;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import br.com.sisa.application.ports.out.PrescriptionRepository;
import br.com.sisa.domain.document.Prescription;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class PrescriptionPersistenceAdapter implements PrescriptionRepository {

    private final PrescriptionJpaRepository prescriptionJpaRepository;

    @Override
    public Prescription save(Prescription prescription) {
        PrescriptionJpaEntity entity = PrescriptionPersistenceMapper.toEntity(prescription);
        PrescriptionJpaEntity saved = prescriptionJpaRepository.save(entity);
        return PrescriptionPersistenceMapper.toDomain(saved);
    }

    @Override
    public Optional<Prescription> findById(UUID id) {
        return prescriptionJpaRepository.findById(id).map(PrescriptionPersistenceMapper::toDomain);
    }

    @Override
    public List<Prescription> findByPatientId(UUID patientId) {
        return prescriptionJpaRepository.findByPatientId(patientId).stream()
                .map(PrescriptionPersistenceMapper::toDomain)
                .toList();
    }
}
