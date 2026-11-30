package br.com.sisa.application.usecases.document;

import java.util.List;
import java.util.UUID;

import br.com.sisa.domain.document.Prescription;

public interface ListPrescriptionsUseCase {

    List<Prescription> listByPatient(UUID patientId);
}
