package br.com.sisa.application.ports.out;

import br.com.sisa.domain.account.AuthenticatedUser;

public interface AccountRepository {

    /**
     * Looks up the local user by email; if none exists yet, provisions one
     * with no roles (an admin assigns roles afterwards).
     */
    AuthenticatedUser findOrCreateByEmail(String email, String name);
}
