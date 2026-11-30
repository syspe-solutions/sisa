package br.com.sisa.application.usecases.document;

import java.util.List;
import java.util.UUID;

import br.com.sisa.domain.document.MedicalCertificate;

public interface ListMedicalCertificatesUseCase {

    List<MedicalCertificate> listByPatient(UUID patientId);
}
