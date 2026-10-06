package br.com.sisa.adapters.inbound.mappers.v1;

import br.com.sisa.adapters.inbound.dto.v1.CreateUserRequest;
import br.com.sisa.adapters.inbound.dto.v1.MeResponse;
import br.com.sisa.adapters.inbound.dto.v1.RoleResponse;
import br.com.sisa.adapters.inbound.dto.v1.UpdateUserRequest;
import br.com.sisa.adapters.inbound.dto.v1.UserResponse;
import br.com.sisa.application.usecases.account.commands.UserCommand;
import br.com.sisa.domain.account.AuthenticatedUser;
import br.com.sisa.domain.account.Role;
import br.com.sisa.domain.account.UserAccount;

public final class UserWebMapper {

    private UserWebMapper() {
    }

    public static UserCommand toCommand(CreateUserRequest request) {
        return new UserCommand(
                request.name(), request.email(), request.cpf(), request.licenseNumber(), request.roleIds(),
                request.temporaryPassword());
    }

    public static UserCommand toCommand(UpdateUserRequest request) {
        return new UserCommand(
                request.name(), null, request.cpf(), request.licenseNumber(), request.roleIds(), null);
    }

    public static UserResponse toResponse(UserAccount user) {
        return new UserResponse(
                user.id(), user.name(), user.email(), user.cpf(), user.licenseNumber(), user.active(),
                user.mustChangePassword(), user.roles().stream().map(UserWebMapper::toResponse).toList());
    }

    public static MeResponse toMeResponse(AuthenticatedUser user) {
        return new MeResponse(
                user.getId(), user.getEmail(), user.getName(), user.getLicenseNumber(),
                user.isMustChangePassword(), user.getRoles());
    }

    public static RoleResponse toResponse(Role role) {
        return new RoleResponse(role.id(), role.name(), role.authorities());
    }
}
