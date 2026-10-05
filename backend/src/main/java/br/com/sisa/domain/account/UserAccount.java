package br.com.sisa.domain.account;

import java.util.List;
import java.util.UUID;

/** A user as managed by administrators. Identity (login) lives in Auth0; the email links the two. */
public record UserAccount(
        UUID id,
        String name,
        String email,
        String cpf,
        String licenseNumber,
        boolean active,
        List<Role> roles) {

    public static UserAccount register(
            String name, String email, String cpf, String licenseNumber, List<Role> roles) {
        return new UserAccount(UUID.randomUUID(), name, email, cpf, licenseNumber, true, roles);
    }

    public UserAccount update(String name, String cpf, String licenseNumber, List<Role> roles) {
        return new UserAccount(id, name, email, cpf, licenseNumber, active, roles);
    }

    public UserAccount withActive(boolean active) {
        return new UserAccount(id, name, email, cpf, licenseNumber, active, roles);
    }

    public boolean isAdmin() {
        return roles.stream().anyMatch(Role::grantsAdmin);
    }
}
