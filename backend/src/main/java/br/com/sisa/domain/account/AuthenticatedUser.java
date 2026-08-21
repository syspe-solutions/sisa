package br.com.sisa.domain.account;

import java.util.List;
import java.util.UUID;

import lombok.Getter;

/**
 * The local identity + RBAC view of whoever Auth0 just authenticated —
 * resolved by email on every request, provisioned on first login. See
 * {@link br.com.sisa.application.ports.out.AccountRepository}.
 */
@Getter
public class AuthenticatedUser {

    private final UUID id;
    private final String email;
    private final String name;
    private final List<String> roles;

    private AuthenticatedUser(UUID id, String email, String name, List<String> roles) {
        this.id = id;
        this.email = email;
        this.name = name;
        this.roles = roles;
    }

    public static AuthenticatedUser of(UUID id, String email, String name, List<String> roles) {
        return new AuthenticatedUser(id, email, name, roles);
    }
}
