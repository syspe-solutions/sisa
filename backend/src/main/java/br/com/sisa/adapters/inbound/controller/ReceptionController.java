package br.com.sisa.adapters.inbound.controller;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.sisa.adapters.inbound.dto.CreateReceptionRequest;
import br.com.sisa.adapters.inbound.dto.VisitResponse;
import br.com.sisa.adapters.inbound.mappers.ReceptionWebMapper;
import br.com.sisa.application.usecases.reception.CreateVisitUseCase;
import br.com.sisa.application.usecases.reception.FindVisitUseCase;
import br.com.sisa.application.usecases.reception.ListVisitsUseCase;
import br.com.sisa.application.usecases.reception.VisitDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/receptions")
@RequiredArgsConstructor
public class ReceptionController {

    private final CreateVisitUseCase createVisitUseCase;
    private final FindVisitUseCase findVisitUseCase;
    private final ListVisitsUseCase listVisitsUseCase;

    @PostMapping
    public ResponseEntity<VisitResponse> create(@Valid @RequestBody CreateReceptionRequest request) {
        VisitDetails details = createVisitUseCase.create(ReceptionWebMapper.toCommand(request));
        return ResponseEntity
                .created(URI.create("/api/v1/receptions/" + details.visit().getId()))
                .body(ReceptionWebMapper.toResponse(details));
    }

    @GetMapping("/{id}")
    public VisitResponse findById(@PathVariable UUID id) {
        return ReceptionWebMapper.toResponse(findVisitUseCase.findById(id));
    }

    @GetMapping("/by-code/{code}")
    public VisitResponse findByCode(@PathVariable String code) {
        return ReceptionWebMapper.toResponse(findVisitUseCase.findByCallCode(code));
    }

    @GetMapping
    public List<VisitResponse> list() {
        return listVisitsUseCase.list().stream()
                .map(ReceptionWebMapper::toResponse)
                .toList();
    }
}
