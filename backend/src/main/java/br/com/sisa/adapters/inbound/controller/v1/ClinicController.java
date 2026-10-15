package br.com.sisa.adapters.inbound.controller.v1;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.sisa.adapters.inbound.dto.v1.ClinicResponse;
import br.com.sisa.adapters.inbound.dto.v1.UpdateClinicRequest;
import br.com.sisa.application.usecases.clinic.ClinicManagementUseCase;
import br.com.sisa.application.usecases.clinic.commands.ClinicCommand;
import br.com.sisa.domain.clinic.Clinic;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/** The clinic of this installation. Reading is public (the totem and the TV panel show its name);
 * changing it is admin-only. */
@RestController
@RequestMapping(ApiV1.PREFIX + "/clinic")
@RequiredArgsConstructor
public class ClinicController {

    private final ClinicManagementUseCase clinicManagementUseCase;

    @GetMapping
    public ClinicResponse get() {
        return toResponse(clinicManagementUseCase.get());
    }

    @PutMapping
    public ClinicResponse update(@Valid @RequestBody UpdateClinicRequest request) {
        return toResponse(clinicManagementUseCase.update(
                new ClinicCommand(request.name(), request.cnpj(), request.cnes())));
    }

    private static ClinicResponse toResponse(Clinic clinic) {
        return new ClinicResponse(clinic.name(), clinic.cnpj(), clinic.cnes());
    }
}
