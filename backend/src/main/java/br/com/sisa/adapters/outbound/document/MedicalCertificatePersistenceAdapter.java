package br.com.sisa.adapters.outbound.document;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import br.com.sisa.application.ports.out.MedicalCertificateRepository;
import br.com.sisa.domain.document.MedicalCertificate;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class MedicalCertificatePersistenceAdapter implements MedicalCertificateRepository {

    private final MedicalCertificateJpaRepository medicalCertificateJpaRepository;

    @Override
    public MedicalCertificate save(MedicalCertificate medicalCertificate) {
        MedicalCertificateJpaEntity entity = MedicalCertificatePersistenceMapper.toEntity(medicalCertificate);
        MedicalCertificateJpaEntity saved = medicalCertificateJpaRepository.save(entity);
        return MedicalCertificatePersistenceMapper.toDomain(saved);
    }

    @Override
    public Optional<MedicalCertificate> findById(UUID id) {
        return medicalCertificateJpaRepository.findById(id).map(MedicalCertificatePersistenceMapper::toDomain);
    }

    @Override
    public List<MedicalCertificate> findByPatientId(UUID patientId) {
        return medicalCertificateJpaRepository.findByPatientId(patientId).stream()
                .map(MedicalCertificatePersistenceMapper::toDomain)
                .toList();
    }
}
