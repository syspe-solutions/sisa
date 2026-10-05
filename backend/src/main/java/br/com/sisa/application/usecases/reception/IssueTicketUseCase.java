package br.com.sisa.application.usecases.reception;

import br.com.sisa.application.usecases.reception.commands.IssueTicketCommand;

public interface IssueTicketUseCase {
    TicketDetails issue(IssueTicketCommand command);
}
