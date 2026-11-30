package br.com.sisa.application.usecases.document;

import br.com.sisa.application.usecases.document.commands.CreateAttendanceDeclarationCommand;
import br.com.sisa.domain.document.AttendanceDeclaration;

public interface CreateAttendanceDeclarationUseCase {

    AttendanceDeclaration create(CreateAttendanceDeclarationCommand command);
}
