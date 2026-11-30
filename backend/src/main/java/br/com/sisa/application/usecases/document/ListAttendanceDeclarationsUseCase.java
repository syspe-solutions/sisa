package br.com.sisa.application.usecases.document;

import java.util.List;
import java.util.UUID;

import br.com.sisa.domain.document.AttendanceDeclaration;

public interface ListAttendanceDeclarationsUseCase {

    List<AttendanceDeclaration> listByPatient(UUID patientId);
}
