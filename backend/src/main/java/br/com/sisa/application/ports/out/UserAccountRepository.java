package br.com.sisa.application.ports.out;

import java.util.Optional;
import java.util.UUID;

import br.com.sisa.application.common.PageResult;
import br.com.sisa.domain.account.UserAccount;

public interface UserAccountRepository {

    /** Matches name or email (case-insensitive); {@code active} null means "either". */
    PageResult<UserAccount> search(String query, Boolean active, int page, int size);

    Optional<UserAccount> findById(UUID id);

    Optional<UserAccount> findByEmail(String email);

    Optional<UserAccount> findByCpf(String cpf);

    /** Inserts or updates the user and replaces their roles; the stored password is left untouched. */
    UserAccount save(UserAccount user);

    /** Like {@link #save}, but also stores the given password hash (and flags it as temporary). */
    UserAccount saveWithTemporaryPassword(UserAccount user, String passwordHash);
}
