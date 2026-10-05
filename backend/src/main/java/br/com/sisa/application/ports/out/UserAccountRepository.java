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

    /** Inserts or updates the user and replaces their roles with the given ones. */
    UserAccount save(UserAccount user);
}
