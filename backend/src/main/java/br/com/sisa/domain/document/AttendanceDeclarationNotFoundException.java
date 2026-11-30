package br.com.sisa.domain.document;

import java.util.UUID;

import br.com.sisa.domain.exception.ResourceNotFoundException;

public class AttendanceDeclarationNotFoundException extends ResourceNotFoundException {

    public AttendanceDeclarationNotFoundException(UUID id) {
        super("Attendance declaration not found: " + id);
    }
}
