package br.com.sisa.adapters.inbound.controller.v1;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.sisa.adapters.inbound.dto.v1.PageResponse;
import br.com.sisa.adapters.inbound.dto.v1.PatientRequest;
import br.com.sisa.adapters.inbound.dto.v1.PatientResponse;
import br.com.sisa.adapters.inbound.dto.v1.VisitResponse;
import br.com.sisa.adapters.inbound.mappers.v1.PatientWebMapper;
import br.com.sisa.adapters.inbound.mappers.v1.ReceptionWebMapper;
import br.com.sisa.application.usecases.patient.PatientManagementUseCase;
import br.com.sisa.domain.patient.Patient;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(ApiV1.PREFIX + "/patients")
@RequiredArgsConstructor
public class PatientController {

    private final PatientManagementUseCase patientManagementUseCase;

    @GetMapping
    public PageResponse<PatientResponse> search(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return PageResponse.of(
                patientManagementUseCase.search(query, page, size).map(PatientWebMapper::toResponse));
    }

    @GetMapping("/{id}")
    public PatientResponse findById(@PathVariable UUID id) {
        return PatientWebMapper.toResponse(patientManagementUseCase.findById(id));
    }

    @GetMapping("/by-cpf/{cpf}")
    public PatientResponse findByCpf(@PathVariable String cpf) {
        return PatientWebMapper.toResponse(patientManagementUseCase.findByCpf(cpf));
    }

    @GetMapping("/{id}/visits")
    public List<VisitResponse> visits(@PathVariable UUID id) {
        return patientManagementUseCase.visits(id).stream().map(ReceptionWebMapper::toResponse).toList();
    }

    @PostMapping
    public ResponseEntity<PatientResponse> create(@Valid @RequestBody PatientRequest request) {
        Patient patient = patientManagementUseCase.create(PatientWebMapper.toCommand(request));
        return ResponseEntity
                .created(URI.create(ApiV1.PREFIX + "/patients/" + patient.getId()))
                .body(PatientWebMapper.toResponse(patient));
    }

    @PutMapping("/{id}")
    public PatientResponse update(@PathVariable UUID id, @Valid @RequestBody PatientRequest request) {
        return PatientWebMapper.toResponse(
                patientManagementUseCase.update(id, PatientWebMapper.toCommand(request)));
    }
}
