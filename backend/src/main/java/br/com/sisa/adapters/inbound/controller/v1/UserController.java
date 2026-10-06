package br.com.sisa.adapters.inbound.controller.v1;

import java.net.URI;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.sisa.adapters.inbound.dto.v1.CreateUserRequest;
import br.com.sisa.adapters.inbound.dto.v1.PageResponse;
import br.com.sisa.adapters.inbound.dto.v1.ResetPasswordRequest;
import br.com.sisa.adapters.inbound.dto.v1.UpdateUserRequest;
import br.com.sisa.adapters.inbound.dto.v1.UserResponse;
import br.com.sisa.adapters.inbound.mappers.v1.UserWebMapper;
import br.com.sisa.application.usecases.account.UserManagementUseCase;
import br.com.sisa.domain.account.AuthenticatedUser;
import br.com.sisa.domain.account.UserAccount;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(ApiV1.PREFIX + "/users")
@RequiredArgsConstructor
public class UserController {

    private final UserManagementUseCase userManagementUseCase;

    @GetMapping
    public PageResponse<UserResponse> search(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return PageResponse.of(
                userManagementUseCase.search(query, active, page, size).map(UserWebMapper::toResponse));
    }

    @GetMapping("/{id}")
    public UserResponse findById(@PathVariable UUID id) {
        return UserWebMapper.toResponse(userManagementUseCase.findById(id));
    }

    @PostMapping
    public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest request) {
        UserAccount user = userManagementUseCase.create(UserWebMapper.toCommand(request));
        return ResponseEntity
                .created(URI.create(ApiV1.PREFIX + "/users/" + user.id()))
                .body(UserWebMapper.toResponse(user));
    }

    @PutMapping("/{id}")
    public UserResponse update(
            @CurrentUser AuthenticatedUser actor,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateUserRequest request) {
        return UserWebMapper.toResponse(
                userManagementUseCase.update(actor.getId(), id, UserWebMapper.toCommand(request)));
    }

    @PostMapping("/{id}/reset-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resetPassword(@PathVariable UUID id, @Valid @RequestBody ResetPasswordRequest request) {
        userManagementUseCase.resetPassword(id, request.temporaryPassword());
    }

    @PostMapping("/{id}/activate")
    public UserResponse activate(@PathVariable UUID id) {
        return UserWebMapper.toResponse(userManagementUseCase.activate(id));
    }

    @PostMapping("/{id}/deactivate")
    public UserResponse deactivate(@CurrentUser AuthenticatedUser actor, @PathVariable UUID id) {
        return UserWebMapper.toResponse(userManagementUseCase.deactivate(actor.getId(), id));
    }
}
