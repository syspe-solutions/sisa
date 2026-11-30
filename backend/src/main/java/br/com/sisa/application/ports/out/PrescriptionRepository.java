package br.com.sisa.application.ports.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.sisa.domain.document.Prescription;

public interface PrescriptionRepository {

    Prescription save(Prescription prescription);

    Optional<Prescription> findById(UUID id);

    List<Prescription> findByPatientId(UUID patientId);
}
