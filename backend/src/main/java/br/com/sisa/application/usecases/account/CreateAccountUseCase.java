package br.com.sisa.application.usecases.account;

import br.com.sisa.application.usecases.account.commands.CreateAccountCommand;
import br.com.sisa.domain.account.UserAccount;

public interface CreateAccountUseCase {
    UserAccount create(CreateAccountCommand command);
}
