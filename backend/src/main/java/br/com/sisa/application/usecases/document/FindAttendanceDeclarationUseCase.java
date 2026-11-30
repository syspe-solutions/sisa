package br.com.sisa.application.usecases.document;

import java.util.UUID;

import br.com.sisa.domain.document.AttendanceDeclaration;

public interface FindAttendanceDeclarationUseCase {

    AttendanceDeclaration findById(UUID id);
}
