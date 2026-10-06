package br.com.sisa.application.usecases.account;

import java.util.UUID;

import br.com.sisa.application.common.PageResult;
import br.com.sisa.application.usecases.account.commands.UserCommand;
import br.com.sisa.domain.account.UserAccount;

public interface UserManagementUseCase {

    PageResult<UserAccount> search(String query, Boolean active, Integer page, Integer size);

    UserAccount findById(UUID id);

    /** Registers a user who signs in with this email and the given temporary password. */
    UserAccount create(UserCommand command);

    UserAccount update(UUID actorId, UUID id, UserCommand command);

    /** Sets a new temporary password; the person must replace it on the next sign-in. */
    void resetPassword(UUID id, String temporaryPassword);

    UserAccount activate(UUID id);

    UserAccount deactivate(UUID actorId, UUID id);
}
