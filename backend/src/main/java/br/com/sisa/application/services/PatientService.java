package br.com.sisa.application.services;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import br.com.sisa.application.common.PageRequests;
import br.com.sisa.application.common.PageResult;
import br.com.sisa.application.ports.out.PatientRepository;
import br.com.sisa.application.ports.out.VisitRepository;
import br.com.sisa.application.usecases.patient.PatientManagementUseCase;
import br.com.sisa.application.usecases.patient.commands.PatientCommand;
import br.com.sisa.application.usecases.reception.VisitDetails;
import br.com.sisa.domain.patient.Cpf;
import br.com.sisa.domain.patient.DuplicatePatientCpfException;
import br.com.sisa.domain.patient.Patient;
import br.com.sisa.domain.patient.PatientNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PatientService implements PatientManagementUseCase {

    private final PatientRepository patientRepository;
    private final VisitRepository visitRepository;

    @Override
    public PageResult<Patient> search(String query, Integer page, Integer size) {
        return patientRepository.search(
                query == null ? "" : query.trim(), PageRequests.page(page), PageRequests.size(size));
    }

    @Override
    public Patient findById(UUID id) {
        return patientRepository.findById(id).orElseThrow(() -> new PatientNotFoundException(id.toString()));
    }

    @Override
    public Patient findByCpf(String cpf) {
        String normalized = Cpf.normalize(cpf);
        return patientRepository.findByCpf(normalized).orElseThrow(() -> new PatientNotFoundException(normalized));
    }

    @Override
    public Patient create(PatientCommand command) {
        String cpf = Cpf.normalize(command.cpf());
        if (patientRepository.findByCpf(cpf).isPresent()) {
            throw new DuplicatePatientCpfException(cpf);
        }
        return patientRepository.save(
                Patient.register(cpf, command.patientName().trim(), command.age(), command.sex()));
    }

    @Override
    public Patient update(UUID id, PatientCommand command) {
        Patient patient = findById(id);
        String cpf = Cpf.normalize(command.cpf());
        patientRepository.findByCpf(cpf)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new DuplicatePatientCpfException(cpf);
                });
        return patientRepository.save(
                patient.update(cpf, command.patientName().trim(), command.age(), command.sex()));
    }

    @Override
    public List<VisitDetails> visits(UUID id) {
        Patient patient = findById(id);
        return visitRepository.findByPatientId(id).stream()
                .map(visit -> new VisitDetails(visit, patient.getPatientName(), patient.getAge(), patient.getSex()))
                .toList();
    }
}
