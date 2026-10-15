package br.com.sisa.application.services;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import br.com.sisa.application.ports.out.ServiceTypeRepository;
import br.com.sisa.application.ports.out.VisitMovementRepository;
import br.com.sisa.application.ports.out.VisitRepository;
import br.com.sisa.application.usecases.reception.IssueTicketUseCase;
import br.com.sisa.application.usecases.reception.TicketDetails;
import br.com.sisa.application.usecases.reception.commands.IssueTicketCommand;
import br.com.sisa.domain.reception.DuplicateCallCodeException;
import br.com.sisa.domain.reception.MovementType;
import br.com.sisa.domain.reception.ServiceType;
import br.com.sisa.domain.reception.ServiceTypeNotFoundException;
import br.com.sisa.domain.reception.TicketLimitReachedException;
import br.com.sisa.domain.reception.Visit;
import br.com.sisa.domain.reception.VisitMovement;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketService implements IssueTicketUseCase {

    private static final int MAX_CODE = 999;
    // Two totems (or a totem and the reception) can pick the same number at once; the unique
    // index rejects the loser, which simply takes the next number.
    private static final int MAX_ATTEMPTS = 3;

    private final VisitRepository visitRepository;
    private final ServiceTypeRepository serviceTypeRepository;
    private final VisitMovementRepository visitMovementRepository;

    @Override
    public TicketDetails issue(IssueTicketCommand command) {
        ServiceType serviceType = serviceTypeRepository.findByCode(command.serviceTypeCode())
                .orElseThrow(() -> new ServiceTypeNotFoundException(command.serviceTypeCode()));

        for (int attempt = 1; ; attempt++) {
            LocalDateTime issuedAt = LocalDateTime.now();
            String code = nextCode(issuedAt.toLocalDate());
            try {
                Visit ticket = visitRepository.save(Visit.issueTicket(serviceType.id(), code, issuedAt));
                visitMovementRepository.save(
                        VisitMovement.of(ticket.getId(), MovementType.TICKET_ISSUED, ticket.getArrivedAt()));
                return new TicketDetails(ticket, serviceType);
            } catch (DataIntegrityViolationException duplicateCallCode) {
                if (attempt == MAX_ATTEMPTS) {
                    throw new DuplicateCallCodeException(code);
                }
            }
        }
    }

    private String nextCode(LocalDate date) {
        int last = visitRepository.findCallCodesByDate(date).stream()
                .filter(code -> code.matches("\\d{3}"))
                .mapToInt(Integer::parseInt)
                .max()
                .orElse(0);
        if (last >= MAX_CODE) {
            throw new TicketLimitReachedException();
        }
        return "%03d".formatted(last + 1);
    }
}
