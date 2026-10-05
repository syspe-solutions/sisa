package br.com.sisa.application.usecases.account;

import java.util.UUID;

import br.com.sisa.application.common.PageResult;
import br.com.sisa.application.usecases.account.commands.UserCommand;
import br.com.sisa.domain.account.UserAccount;

public interface UserManagementUseCase {

    PageResult<UserAccount> search(String query, Boolean active, Integer page, Integer size);

    UserAccount findById(UUID id);

    /** Pre-registers a user; they sign in through Auth0 with this email and inherit these roles. */
    UserAccount create(UserCommand command);

    UserAccount update(UUID actorId, UUID id, UserCommand command);

    UserAccount activate(UUID id);

    UserAccount deactivate(UUID actorId, UUID id);
}
