package br.com.sisa.application.services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;

import br.com.sisa.application.ports.out.AttendanceDeclarationRepository;
import br.com.sisa.application.ports.out.ClinicRepository;
import br.com.sisa.application.ports.out.PatientRepository;
import br.com.sisa.application.ports.out.PdfRenderer;
import br.com.sisa.application.usecases.document.CreateAttendanceDeclarationUseCase;
import br.com.sisa.application.usecases.document.FindAttendanceDeclarationUseCase;
import br.com.sisa.application.usecases.document.GenerateAttendanceDeclarationPdfUseCase;
import br.com.sisa.application.usecases.document.ListAttendanceDeclarationsUseCase;
import br.com.sisa.application.usecases.document.commands.CreateAttendanceDeclarationCommand;
import br.com.sisa.domain.clinic.Clinic;
import br.com.sisa.domain.clinic.ClinicNotConfiguredException;
import br.com.sisa.domain.document.AttendanceDeclaration;
import br.com.sisa.domain.document.AttendanceDeclarationNotFoundException;
import br.com.sisa.domain.patient.Patient;
import br.com.sisa.domain.patient.PatientNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AttendanceDeclarationService implements CreateAttendanceDeclarationUseCase,
        FindAttendanceDeclarationUseCase, ListAttendanceDeclarationsUseCase, GenerateAttendanceDeclarationPdfUseCase {

    private final AttendanceDeclarationRepository attendanceDeclarationRepository;
    private final PatientRepository patientRepository;
    private final ClinicRepository clinicRepository;
    private final PdfRenderer pdfRenderer;

    @Override
    public AttendanceDeclaration create(CreateAttendanceDeclarationCommand command) {
        patientRepository.findById(command.patientId())
                .orElseThrow(() -> new PatientNotFoundException(command.patientId().toString()));
        AttendanceDeclaration attendanceDeclaration = AttendanceDeclaration.issue(
                command.patientId(),
                command.visitId(),
                command.issuedByUserId(),
                command.issuedByName(),
                command.issuedByLicenseNumber(),
                command.attendanceDate(),
                command.attendanceStartTime(),
                command.attendanceEndTime(),
                command.purpose());
        return attendanceDeclarationRepository.save(attendanceDeclaration);
    }

    @Override
    public AttendanceDeclaration findById(UUID id) {
        return attendanceDeclarationRepository.findById(id)
                .orElseThrow(() -> new AttendanceDeclarationNotFoundException(id));
    }

    @Override
    public List<AttendanceDeclaration> listByPatient(UUID patientId) {
        return attendanceDeclarationRepository.findByPatientId(patientId);
    }

    @Override
    public byte[] generatePdf(UUID id) {
        AttendanceDeclaration attendanceDeclaration = findById(id);
        Patient patient = patientRepository.findById(attendanceDeclaration.getPatientId())
                .orElseThrow(() -> new PatientNotFoundException(attendanceDeclaration.getPatientId().toString()));
        Clinic clinic = clinicRepository.find().orElseThrow(ClinicNotConfiguredException::new);

        Map<String, Object> model = new HashMap<>();
        model.put("clinic", clinic);
        model.put("patient", patient);
        model.put("attendanceDeclaration", attendanceDeclaration);
        return pdfRenderer.render("attendance-declaration", model);
    }
}
