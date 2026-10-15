package br.com.sisa.adapters.inbound.controller.v1;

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

import br.com.sisa.adapters.inbound.dto.v1.CreateTriageRequest;
import br.com.sisa.adapters.inbound.dto.v1.TriageResponse;
import br.com.sisa.adapters.inbound.mappers.v1.TriageWebMapper;
import br.com.sisa.application.usecases.triage.CreateTriageUseCase;
import br.com.sisa.application.usecases.triage.FindTriageUseCase;
import br.com.sisa.application.usecases.triage.ListTriagesUseCase;
import br.com.sisa.domain.triage.Triage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(ApiV1.PREFIX + "/triages")
@RequiredArgsConstructor
public class TriageController {

    private final CreateTriageUseCase createTriageUseCase;
    private final FindTriageUseCase findTriageUseCase;
    private final ListTriagesUseCase listTriagesUseCase;

    @PostMapping
    public ResponseEntity<TriageResponse> create(@Valid @RequestBody CreateTriageRequest request) {
        Triage triage = createTriageUseCase.create(TriageWebMapper.toCommand(request));
        return ResponseEntity
                .created(URI.create(ApiV1.PREFIX + "/triages/" + triage.getId()))
                .body(TriageWebMapper.toResponse(triage));
    }

    @GetMapping("/{id}")
    public TriageResponse findById(@PathVariable UUID id) {
        return TriageWebMapper.toResponse(findTriageUseCase.findById(id));
    }

    @GetMapping("/by-visit/{visitId}")
    public TriageResponse findByVisitId(@PathVariable UUID visitId) {
        return TriageWebMapper.toResponse(findTriageUseCase.findByVisitId(visitId));
    }

    @GetMapping
    public List<TriageResponse> list() {
        return listTriagesUseCase.list().stream()
                .map(TriageWebMapper::toResponse)
                .toList();
    }
}
