package br.com.sisa.adapters.inbound.controller.v1;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.sisa.adapters.inbound.dto.v1.CreateEnvironmentRequest;
import br.com.sisa.adapters.inbound.dto.v1.EnvironmentResponse;
import br.com.sisa.adapters.inbound.dto.v1.QueuedVisitResponse;
import br.com.sisa.adapters.inbound.dto.v1.UpdateEnvironmentRequest;
import br.com.sisa.adapters.inbound.mappers.v1.EnvironmentWebMapper;
import br.com.sisa.application.usecases.environment.EnvironmentManagementUseCase;
import br.com.sisa.application.usecases.environment.EnvironmentQueueUseCase;
import br.com.sisa.domain.environment.Environment;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/** Reading is open to staff (operators pick where they call from); changes are admin-only. */
@RestController
@RequestMapping(ApiV1.PREFIX + "/environments")
@RequiredArgsConstructor
public class EnvironmentController {

    private final EnvironmentManagementUseCase environmentManagementUseCase;
    private final EnvironmentQueueUseCase environmentQueueUseCase;

    @GetMapping
    public List<EnvironmentResponse> list() {
        return environmentManagementUseCase.list().stream()
                .map(EnvironmentWebMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public EnvironmentResponse findById(@PathVariable UUID id) {
        return EnvironmentWebMapper.toResponse(environmentManagementUseCase.findById(id));
    }

    /** Who is waiting for this environment, in calling order. */
    @GetMapping("/{id}/queue")
    public List<QueuedVisitResponse> queue(@PathVariable UUID id) {
        return environmentQueueUseCase.queue(id).stream()
                .map(queued -> new QueuedVisitResponse(queued.visitId(), queued.callCode(),
                        queued.serviceTypeName(), queued.patientName(), queued.riskColor(),
                        queued.destinationType(), queued.arrivedAt()))
                .toList();
    }

    @PostMapping
    public ResponseEntity<EnvironmentResponse> create(@Valid @RequestBody CreateEnvironmentRequest request) {
        Environment created = environmentManagementUseCase.create(EnvironmentWebMapper.toCommand(request));
        return ResponseEntity
                .created(URI.create(ApiV1.PREFIX + "/environments/" + created.id()))
                .body(EnvironmentWebMapper.toResponse(created));
    }

    @PutMapping("/{id}")
    public EnvironmentResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateEnvironmentRequest request) {
        return EnvironmentWebMapper.toResponse(
                environmentManagementUseCase.update(id, EnvironmentWebMapper.toCommand(request)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        environmentManagementUseCase.delete(id);
    }
}
