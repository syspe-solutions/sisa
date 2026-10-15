package br.com.sisa.adapters.inbound.controller.v1;

import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.sisa.adapters.inbound.dto.v1.ForwardVisitRequest;
import br.com.sisa.adapters.inbound.dto.v1.JourneyStepResponse;
import br.com.sisa.adapters.inbound.dto.v1.VisitFlowResponse;
import br.com.sisa.application.usecases.reception.VisitDetails;
import br.com.sisa.application.usecases.reception.VisitFlowUseCase;
import br.com.sisa.application.usecases.reception.VisitJourneyUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/** A visit's journey after it was called: start the attendance, forward to another kind of environment,
 * finish, and read back every step taken. */
@RestController
@RequestMapping(ApiV1.PREFIX + "/visits")
@RequiredArgsConstructor
public class VisitFlowController {

    private final VisitFlowUseCase visitFlowUseCase;
    private final VisitJourneyUseCase visitJourneyUseCase;

    @PostMapping("/{id}/start")
    public VisitFlowResponse start(@PathVariable UUID id) {
        return toResponse(visitFlowUseCase.startAttendance(id));
    }

    @PostMapping("/{id}/forward")
    public VisitFlowResponse forward(@PathVariable UUID id, @Valid @RequestBody ForwardVisitRequest request) {
        return toResponse(visitFlowUseCase.forward(id, request.destination()));
    }

    @PostMapping("/{id}/finish")
    public VisitFlowResponse finish(@PathVariable UUID id) {
        return toResponse(visitFlowUseCase.finish(id));
    }

    /** Every step of the visit so far, oldest first, with the time spent between them. */
    @GetMapping("/{id}/journey")
    public List<JourneyStepResponse> journey(@PathVariable UUID id) {
        return visitJourneyUseCase.journey(id).stream()
                .map(step -> new JourneyStepResponse(step.type(), step.occurredAt(), step.environmentId(),
                        step.environmentName(), step.destinationType(), step.secondsSincePrevious()))
                .toList();
    }

    private static VisitFlowResponse toResponse(VisitDetails details) {
        return new VisitFlowResponse(details.visit().getId(), details.visit().getCallCode(),
                details.visit().getStatus(), details.visit().getDestinationType(),
                details.visit().getCalledEnvironmentId(), details.patientName());
    }
}
