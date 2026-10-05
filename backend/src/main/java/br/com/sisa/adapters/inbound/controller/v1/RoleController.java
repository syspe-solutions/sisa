package br.com.sisa.adapters.inbound.controller.v1;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.sisa.adapters.inbound.dto.v1.RoleResponse;
import br.com.sisa.adapters.inbound.mappers.v1.UserWebMapper;
import br.com.sisa.application.usecases.account.ListRolesUseCase;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(ApiV1.PREFIX + "/roles")
@RequiredArgsConstructor
public class RoleController {

    private final ListRolesUseCase listRolesUseCase;

    @GetMapping
    public List<RoleResponse> list() {
        return listRolesUseCase.list().stream().map(UserWebMapper::toResponse).toList();
    }
}
