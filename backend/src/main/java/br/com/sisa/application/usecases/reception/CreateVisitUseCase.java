package br.com.sisa.application.usecases.reception;

import br.com.sisa.application.usecases.reception.commands.CheckInVisitCommand;

public interface CreateVisitUseCase {
    VisitDetails create(CheckInVisitCommand command);
}
