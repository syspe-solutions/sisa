package br.com.sisa.application.usecases.document;

import br.com.sisa.application.usecases.document.commands.CreateMedicalCertificateCommand;
import br.com.sisa.domain.document.MedicalCertificate;

public interface CreateMedicalCertificateUseCase {

    MedicalCertificate create(CreateMedicalCertificateCommand command);
}
