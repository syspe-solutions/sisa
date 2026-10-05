package br.com.sisa.adapters.inbound.controller.v1;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.sisa.adapters.inbound.dto.v1.IssueTicketRequest;
import br.com.sisa.adapters.inbound.dto.v1.TicketResponse;
import br.com.sisa.adapters.inbound.mappers.v1.ReceptionWebMapper;
import br.com.sisa.application.usecases.reception.IssueTicketUseCase;
import br.com.sisa.application.usecases.reception.commands.IssueTicketCommand;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(ApiV1.PREFIX + "/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final IssueTicketUseCase issueTicketUseCase;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TicketResponse issue(@Valid @RequestBody IssueTicketRequest request) {
        return ReceptionWebMapper.toResponse(
                issueTicketUseCase.issue(new IssueTicketCommand(request.serviceTypeCode())));
    }
}
