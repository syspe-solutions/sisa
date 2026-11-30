package br.com.sisa.application.ports.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.sisa.domain.document.MedicalCertificate;

public interface MedicalCertificateRepository {

    MedicalCertificate save(MedicalCertificate medicalCertificate);

    Optional<MedicalCertificate> findById(UUID id);

    List<MedicalCertificate> findByPatientId(UUID patientId);
}
