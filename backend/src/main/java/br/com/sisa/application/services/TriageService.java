package br.com.sisa.application.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import br.com.sisa.application.ports.out.TriageRepository;
import br.com.sisa.application.ports.out.VisitMovementRepository;
import br.com.sisa.application.ports.out.VisitRepository;
import br.com.sisa.application.usecases.triage.CreateTriageUseCase;
import br.com.sisa.application.usecases.triage.FindTriageUseCase;
import br.com.sisa.application.usecases.triage.ListTriagesUseCase;
import br.com.sisa.application.usecases.triage.commands.CreateTriageCommand;
import br.com.sisa.domain.environment.EnvironmentType;
import br.com.sisa.domain.reception.Visit;
import br.com.sisa.domain.reception.VisitMovement;
import br.com.sisa.domain.triage.Triage;
import br.com.sisa.domain.triage.TriageNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TriageService implements CreateTriageUseCase, FindTriageUseCase, ListTriagesUseCase {

    private final TriageRepository triageRepository;
    private final VisitRepository visitRepository;
    private final VisitMovementRepository visitMovementRepository;

    @Override
    public Triage create(CreateTriageCommand command) {
        Triage triage = Triage.classify(
                command.visitId(),
                command.chiefComplaint(),
                command.riskColor(),
                command.flowchart(),
                command.practitionerName(),
                command.practitionerLicenseNumber());
        Triage saved = triageRepository.save(triage);
        routeToConsultation(saved.getVisitId());
        return saved;
    }

    // Once classified, the person leaves the triage queue for the doctors' one.
    private void routeToConsultation(UUID visitId) {
        visitRepository.findById(visitId)
                .filter(Visit::canBeForwarded)
                .ifPresent(visit -> {
                    visitRepository.save(visit.forwardTo(EnvironmentType.CONSULTATION_ROOM));
                    visitMovementRepository.save(VisitMovement.forwarded(visit.getId(), LocalDateTime.now(),
                            EnvironmentType.CONSULTATION_ROOM));
                });
    }

    @Override
    public Triage findById(UUID id) {
        return triageRepository.findById(id)
                .orElseThrow(() -> new TriageNotFoundException(id));
    }

    @Override
    public Triage findByVisitId(UUID visitId) {
        return triageRepository.findByVisitId(visitId)
                .orElseThrow(() -> TriageNotFoundException.forVisit(visitId));
    }

    @Override
    public List<Triage> list() {
        return triageRepository.findAll();
    }
}
