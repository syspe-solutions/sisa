package br.com.sisa.domain.account;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.UUID;

import lombok.Getter;

/**
 * The signed-in user as the API sees them: local identity plus the authorities (RBAC slugs)
 * their roles grant. Serializable because it travels inside the HTTP session.
 */
@Getter
public class AuthenticatedUser implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final UUID id;
    private final String email;
    private final String name;
    private final String licenseNumber;
    private final boolean active;
    private final boolean mustChangePassword;
    private final List<String> roles;

    private AuthenticatedUser(UUID id, String email, String name, String licenseNumber, boolean active,
            boolean mustChangePassword, List<String> roles) {
        this.id = id;
        this.email = email;
        this.name = name;
        this.licenseNumber = licenseNumber;
        this.active = active;
        this.mustChangePassword = mustChangePassword;
        this.roles = List.copyOf(roles);
    }

    public static AuthenticatedUser of(UUID id, String email, String name, String licenseNumber, boolean active,
            boolean mustChangePassword, List<String> roles) {
        return new AuthenticatedUser(id, email, name, licenseNumber, active, mustChangePassword, roles);
    }
}
