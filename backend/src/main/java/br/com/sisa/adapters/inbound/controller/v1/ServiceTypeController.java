package br.com.sisa.adapters.inbound.controller.v1;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.sisa.adapters.inbound.dto.v1.ServiceTypeResponse;
import br.com.sisa.adapters.inbound.mappers.v1.ReceptionWebMapper;
import br.com.sisa.application.usecases.reception.ListServiceTypesUseCase;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(ApiV1.PREFIX + "/service-types")
@RequiredArgsConstructor
public class ServiceTypeController {

    private final ListServiceTypesUseCase listServiceTypesUseCase;

    @GetMapping
    public List<ServiceTypeResponse> list() {
        return listServiceTypesUseCase.list().stream()
                .map(ReceptionWebMapper::toResponse)
                .toList();
    }
}
