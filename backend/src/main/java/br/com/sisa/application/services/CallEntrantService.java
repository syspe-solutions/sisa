package br.com.sisa.application.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import br.com.sisa.application.ports.out.CalledPanelPublisher;
import br.com.sisa.application.ports.out.EnvironmentRepository;
import br.com.sisa.application.ports.out.ServiceTypeRepository;
import br.com.sisa.application.ports.out.VisitMovementRepository;
import br.com.sisa.application.ports.out.VisitRepository;
import br.com.sisa.application.usecases.caller.CallEntrantUseCase;
import br.com.sisa.application.usecases.reception.CalledPanelList;
import br.com.sisa.domain.environment.Environment;
import br.com.sisa.domain.reception.NoCurrentCallException;
import br.com.sisa.domain.reception.NoIssuedTicketException;
import br.com.sisa.domain.reception.NoPreviousCallException;
import br.com.sisa.domain.reception.ServiceType;
import br.com.sisa.domain.reception.ServiceTypeNotFoundException;
import br.com.sisa.domain.reception.Visit;
import br.com.sisa.domain.reception.VisitMovement;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CallEntrantService implements CallEntrantUseCase {

    private final VisitRepository visitRepository;
    private final ServiceTypeRepository serviceTypeRepository;
    private final EnvironmentRepository environmentRepository;
    private final VisitMovementRepository visitMovementRepository;
    private final CalledPanelPublisher calledPanelPublisher;

    @Override
    public CalledPanelList callCurrentEntrant(String serviceTypeCode) {
        ServiceType serviceType = findServiceType(serviceTypeCode);
        Visit currentEntrant = mostRecentlyCalledEntrant(serviceType.id())
                .orElseThrow(() -> new NoCurrentCallException(serviceTypeCode));
        return publish(currentEntrant, serviceType);
    }

    @Override
    public CalledPanelList callNextEntrant(String serviceTypeCode, UUID environmentId) {
        ServiceType serviceType = findServiceType(serviceTypeCode);
        Environment environment = CallEnvironments.requireCallable(environmentRepository, environmentId, serviceType);
        Visit nextEntrant = nextIssuedTicket(serviceType.id())
                .orElseThrow(() -> new NoIssuedTicketException(serviceTypeCode));
        Visit calledEntrant = visitRepository.save(nextEntrant.call(LocalDateTime.now(), environment == null ? null : environment.id()));
        visitMovementRepository.save(VisitMovement.called(calledEntrant.getId(), calledEntrant.getCalledAt(),
                calledEntrant.getCalledEnvironmentId()));
        return publish(calledEntrant, serviceType);
    }

    @Override
    public CalledPanelList callPreviousEntrant(String serviceTypeCode) {
        ServiceType serviceType = findServiceType(serviceTypeCode);
        List<Visit> recentlyCalledEntrants = visitRepository.findMostRecentCalledEntrant(serviceType.id(), 2);
        if (recentlyCalledEntrants.size() < 2) {
            throw new NoPreviousCallException(serviceTypeCode);
        }
        return publish(recentlyCalledEntrants.get(1), serviceType);
    }

    private Optional<Visit> mostRecentlyCalledEntrant(UUID serviceTypeId) {
        return visitRepository.findMostRecentCalledEntrant(serviceTypeId, 1).stream().findFirst();
    }

    // Tickets have no triage yet, so first-come-first-served is the only ordering that makes sense.
    private Optional<Visit> nextIssuedTicket(UUID serviceTypeId) {
        return visitRepository.findIssuedByServiceType(serviceTypeId).stream().findFirst();
    }

    private CalledPanelList publish(Visit entrant, ServiceType serviceType) {
        CalledPanelList calledPanelEntry = new CalledPanelList(entrant.getCallCode(),
                CallEnvironments.roomOf(environmentRepository, entrant, serviceType), null);
        calledPanelPublisher.publish(calledPanelEntry);
        return calledPanelEntry;
    }

    private ServiceType findServiceType(String serviceTypeCode) {
        return serviceTypeRepository.findByCode(serviceTypeCode)
                .orElseThrow(() -> new ServiceTypeNotFoundException(serviceTypeCode));
    }
}
