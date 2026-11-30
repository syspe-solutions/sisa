package br.com.sisa.application.usecases.document;

import br.com.sisa.application.usecases.document.commands.CreatePrescriptionCommand;
import br.com.sisa.domain.document.Prescription;

public interface CreatePrescriptionUseCase {

    Prescription create(CreatePrescriptionCommand command);
}
