package br.com.sisa.testsupport;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.sisa.application.ports.out.PrescriptionRepository;
import br.com.sisa.domain.document.Prescription;

public class InMemoryPrescriptionRepository implements PrescriptionRepository {

    private final List<Prescription> prescriptions = new ArrayList<>();

    @Override
    public Prescription save(Prescription prescription) {
        prescriptions.add(prescription);
        return prescription;
    }

    @Override
    public Optional<Prescription> findById(UUID id) {
        return prescriptions.stream().filter(prescription -> prescription.getId().equals(id)).findFirst();
    }

    @Override
    public List<Prescription> findByPatientId(UUID patientId) {
        return prescriptions.stream().filter(prescription -> prescription.getPatientId().equals(patientId)).toList();
    }
}
