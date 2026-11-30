package br.com.sisa.testsupport;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.sisa.application.ports.out.MedicalCertificateRepository;
import br.com.sisa.domain.document.MedicalCertificate;

public class InMemoryMedicalCertificateRepository implements MedicalCertificateRepository {

    private final List<MedicalCertificate> medicalCertificates = new ArrayList<>();

    @Override
    public MedicalCertificate save(MedicalCertificate medicalCertificate) {
        medicalCertificates.add(medicalCertificate);
        return medicalCertificate;
    }

    @Override
    public Optional<MedicalCertificate> findById(UUID id) {
        return medicalCertificates.stream()
                .filter(medicalCertificate -> medicalCertificate.getId().equals(id))
                .findFirst();
    }

    @Override
    public List<MedicalCertificate> findByPatientId(UUID patientId) {
        return medicalCertificates.stream()
                .filter(medicalCertificate -> medicalCertificate.getPatientId().equals(patientId))
                .toList();
    }
}
