package br.com.sisa.application.usecases.clinic;

import br.com.sisa.application.usecases.clinic.commands.ClinicCommand;
import br.com.sisa.domain.clinic.Clinic;

public interface ClinicManagementUseCase {

    Clinic get();

    Clinic update(ClinicCommand command);
}
