package br.com.sisa.application.services;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

import org.springframework.stereotype.Service;

import br.com.sisa.application.ports.out.EnvironmentRepository;
import br.com.sisa.application.ports.out.VisitMovementRepository;
import br.com.sisa.application.ports.out.VisitRepository;
import br.com.sisa.application.usecases.reception.JourneyStep;
import br.com.sisa.application.usecases.reception.VisitJourneyUseCase;
import br.com.sisa.domain.environment.Environment;
import br.com.sisa.domain.reception.VisitMovement;
import br.com.sisa.domain.reception.VisitNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VisitJourneyService implements VisitJourneyUseCase {

    private final VisitRepository visitRepository;
    private final VisitMovementRepository visitMovementRepository;
    private final EnvironmentRepository environmentRepository;

    @Override
    public List<JourneyStep> journey(UUID visitId) {
        visitRepository.findById(visitId).orElseThrow(() -> new VisitNotFoundException(visitId));
        List<VisitMovement> movements = visitMovementRepository.findByVisitId(visitId);
        return IntStream.range(0, movements.size())
                .mapToObj(index -> toStep(movements.get(index),
                        index == 0 ? null : movements.get(index - 1).occurredAt()))
                .toList();
    }

    private JourneyStep toStep(VisitMovement movement, LocalDateTime previousAt) {
        long secondsSincePrevious = previousAt == null
                ? 0
                : Duration.between(previousAt, movement.occurredAt()).toSeconds();
        String environmentName = movement.environmentId() == null ? null
                : environmentRepository.findById(movement.environmentId()).map(Environment::name).orElse(null);
        return new JourneyStep(movement.type(), movement.occurredAt(), movement.environmentId(), environmentName,
                movement.destinationType(), secondsSincePrevious);
    }
}
