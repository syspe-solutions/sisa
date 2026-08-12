package br.com.sisa.application.services;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import br.com.sisa.application.ports.out.TriageRepository;
import br.com.sisa.application.usecases.triage.CreateTriageUseCase;
import br.com.sisa.application.usecases.triage.FindTriageUseCase;
import br.com.sisa.application.usecases.triage.ListTriagesUseCase;
import br.com.sisa.application.usecases.triage.commands.CreateTriageCommand;
import br.com.sisa.domain.triage.Triage;
import br.com.sisa.domain.triage.TriageNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TriageService implements CreateTriageUseCase, FindTriageUseCase, ListTriagesUseCase {

    private final TriageRepository triageRepository;

    @Override
    public Triage create(CreateTriageCommand command) {
        Triage triage = Triage.classify(
                command.patientName(),
                command.visitNumber(),
                command.age(),
                command.sex(),
                command.arrivedAt(),
                command.chiefComplaint(),
                command.riskColor(),
                command.flowchart(),
                command.practitionerName(),
                command.practitionerLicenseNumber());
        return triageRepository.save(triage);
    }

    @Override
    public Triage findById(UUID id) {
        return triageRepository.findById(id)
                .orElseThrow(() -> new TriageNotFoundException(id));
    }

    @Override
    public List<Triage> list() {
        return triageRepository.findAll();
    }
}
