package br.com.sisa.application.usecases.patient;

import java.util.List;
import java.util.UUID;

import br.com.sisa.application.common.PageResult;
import br.com.sisa.application.usecases.patient.commands.PatientCommand;
import br.com.sisa.application.usecases.reception.VisitDetails;
import br.com.sisa.domain.patient.Patient;

public interface PatientManagementUseCase {

    /** Searches by name or CPF (digits, with or without punctuation); a blank query lists everyone. */
    PageResult<Patient> search(String query, Integer page, Integer size);

    Patient findById(UUID id);

    Patient findByCpf(String cpf);

    Patient create(PatientCommand command);

    Patient update(UUID id, PatientCommand command);

    /** The patient's visits, most recent first. */
    List<VisitDetails> visits(UUID id);
}
