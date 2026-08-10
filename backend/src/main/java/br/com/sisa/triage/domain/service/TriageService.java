package br.com.sisa.triage.domain.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import br.com.sisa.triage.domain.exception.TriageNotFoundException;
import br.com.sisa.triage.domain.model.Triage;
import br.com.sisa.triage.domain.port.in.CreateTriageCommand;
import br.com.sisa.triage.domain.port.in.CreateTriageUseCase;
import br.com.sisa.triage.domain.port.in.FindTriageUseCase;
import br.com.sisa.triage.domain.port.in.ListTriagesUseCase;
import br.com.sisa.triage.domain.port.out.TriageRepository;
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
                command.triageColor(),
                command.flowchart(),
                command.professionalName(),
                command.professionalLicenseNumber());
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
