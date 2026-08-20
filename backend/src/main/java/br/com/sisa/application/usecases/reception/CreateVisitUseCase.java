package br.com.sisa.application.usecases.reception;

import br.com.sisa.application.usecases.reception.commands.CheckInVisitCommand;
import br.com.sisa.domain.reception.Visit;

public interface CreateVisitUseCase {

    Visit create(CheckInVisitCommand command);
}
