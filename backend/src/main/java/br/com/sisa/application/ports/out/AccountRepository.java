package br.com.sisa.application.ports.out;

import java.util.UUID;

import br.com.sisa.domain.account.AuthenticatedUser;

public interface AccountRepository {

    /**
     * Looks up the local user by email; if none exists yet, provisions one
     * with no roles (an admin assigns roles afterwards).
     */
    AuthenticatedUser findOrCreateByEmail(String email, String name);

    /** Grants the admin role to the user (idempotent) and returns them as now seen by the API. */
    AuthenticatedUser promoteToAdmin(UUID userId);
}
