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

import br.com.sisa.adapters.inbound.dto.v1.CreateServiceTypeRequest;
import br.com.sisa.adapters.inbound.dto.v1.ServiceTypeResponse;
import br.com.sisa.adapters.inbound.dto.v1.UpdateServiceTypeRequest;
import br.com.sisa.adapters.inbound.mappers.v1.ReceptionWebMapper;
import br.com.sisa.application.usecases.reception.ListServiceTypesUseCase;
import br.com.sisa.application.usecases.reception.ServiceTypeManagementUseCase;
import br.com.sisa.application.usecases.reception.commands.ServiceTypeCommand;
import br.com.sisa.domain.reception.ServiceType;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(ApiV1.PREFIX + "/service-types")
@RequiredArgsConstructor
public class ServiceTypeController {

    private final ListServiceTypesUseCase listServiceTypesUseCase;
    private final ServiceTypeManagementUseCase serviceTypeManagementUseCase;

    @GetMapping
    public List<ServiceTypeResponse> list() {
        return listServiceTypesUseCase.list().stream()
                .map(ReceptionWebMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public ServiceTypeResponse findById(@PathVariable UUID id) {
        return ReceptionWebMapper.toResponse(serviceTypeManagementUseCase.findById(id));
    }

    @PostMapping
    public ResponseEntity<ServiceTypeResponse> create(@Valid @RequestBody CreateServiceTypeRequest request) {
        ServiceType created = serviceTypeManagementUseCase.create(
                new ServiceTypeCommand(request.code(), request.name()));
        return ResponseEntity
                .created(URI.create(ApiV1.PREFIX + "/service-types/" + created.id()))
                .body(ReceptionWebMapper.toResponse(created));
    }

    @PutMapping("/{id}")
    public ServiceTypeResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateServiceTypeRequest request) {
        return ReceptionWebMapper.toResponse(
                serviceTypeManagementUseCase.update(id, new ServiceTypeCommand(null, request.name())));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        serviceTypeManagementUseCase.delete(id);
    }
}
