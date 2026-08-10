package br.com.sisa.triage.adapter.in.web.v1;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.sisa.triage.adapter.in.web.v1.dto.CreateTriageRequest;
import br.com.sisa.triage.adapter.in.web.v1.dto.TriageResponse;
import br.com.sisa.triage.domain.model.Triage;
import br.com.sisa.triage.domain.port.in.CreateTriageUseCase;
import br.com.sisa.triage.domain.port.in.FindTriageUseCase;
import br.com.sisa.triage.domain.port.in.ListTriagesUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping("/api/v1/triages")
@RequiredArgsConstructor
public class TriageController {

    private final CreateTriageUseCase createTriageUseCase;
    private final FindTriageUseCase findTriageUseCase;
    private final ListTriagesUseCase listTriagesUseCase;

    @PostMapping
    public ResponseEntity<TriageResponse> create(@Valid @RequestBody CreateTriageRequest request) {
        Triage triage = createTriageUseCase.create(TriageWebMapper.toCommand(request));
        return ResponseEntity
                .created(URI.create("/api/v1/triages/" + triage.getId()))
                .body(TriageWebMapper.toResponse(triage));
    }

    @GetMapping("/{id}")
    public TriageResponse findById(@PathVariable UUID id) {
        return TriageWebMapper.toResponse(findTriageUseCase.findById(id));
    }

    @GetMapping
    public List<TriageResponse> list() {
        return listTriagesUseCase.list().stream()
                .map(TriageWebMapper::toResponse)
                .toList();
    }
}
