package br.com.sisa.domain.account;

import java.util.List;
import java.util.UUID;

/** A user as managed by administrators. Passwords are never part of this model. */
public record UserAccount(
        UUID id,
        String name,
        String email,
        String cpf,
        String licenseNumber,
        boolean active,
        boolean mustChangePassword,
        List<Role> roles) {

    /** New accounts always start with a temporary password the person must replace on first sign-in. */
    public static UserAccount register(
            String name, String email, String cpf, String licenseNumber, List<Role> roles) {
        return new UserAccount(UUID.randomUUID(), name, email, cpf, licenseNumber, true, true, roles);
    }

    public UserAccount update(String name, String cpf, String licenseNumber, List<Role> roles) {
        return new UserAccount(id, name, email, cpf, licenseNumber, active, mustChangePassword, roles);
    }

    public UserAccount withActive(boolean active) {
        return new UserAccount(id, name, email, cpf, licenseNumber, active, mustChangePassword, roles);
    }

    public UserAccount withRole(Role role) {
        if (roles.stream().anyMatch(existing -> existing.id().equals(role.id()))) {
            return this;
        }
        List<Role> merged = new java.util.ArrayList<>(roles);
        merged.add(role);
        return new UserAccount(id, name, email, cpf, licenseNumber, active, mustChangePassword, List.copyOf(merged));
    }

    public boolean isAdmin() {
        return roles.stream().anyMatch(Role::grantsAdmin);
    }
}
