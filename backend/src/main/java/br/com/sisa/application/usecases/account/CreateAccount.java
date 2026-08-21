package br.com.sisa.application.usecases.account;

import br.com.sisa.application.usecases.account.commands.CreateAccountCommand;
import br.com.sisa.domain.reception.Visit;

public interface CreateAccount {
    Visit create(CreateAccountCommand command);
}
