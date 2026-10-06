package br.com.sisa.application.ports.out;

import java.util.Optional;
import java.util.UUID;

import br.com.sisa.domain.account.AccountCredentials;
import br.com.sisa.domain.account.AuthenticatedUser;

/** Authentication-side view of accounts: who may sign in and how they are seen once signed in. */
public interface AccountRepository {

    Optional<AccountCredentials> findCredentialsByEmail(String email);

    Optional<AccountCredentials> findCredentialsById(UUID id);

    /** The user as of right now (roles, active flag...), used to revalidate an existing session. */
    Optional<AuthenticatedUser> findAuthenticatedById(UUID id);

    void updatePassword(UUID userId, String passwordHash, boolean mustChangePassword);
}
