package br.com.sisa.application.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.sisa.application.usecases.document.commands.CreateAttendanceDeclarationCommand;
import br.com.sisa.domain.clinic.Clinic;
import br.com.sisa.domain.document.AttendanceDeclaration;
import br.com.sisa.domain.document.AttendanceDeclarationNotFoundException;
import br.com.sisa.domain.patient.Patient;
import br.com.sisa.domain.patient.PatientNotFoundException;
import br.com.sisa.testsupport.InMemoryAttendanceDeclarationRepository;
import br.com.sisa.testsupport.InMemoryClinicRepository;
import br.com.sisa.testsupport.InMemoryPatientRepository;

class AttendanceDeclarationServiceTest {

    private final InMemoryAttendanceDeclarationRepository attendanceDeclarationRepository =
            new InMemoryAttendanceDeclarationRepository();
    private final InMemoryPatientRepository patientRepository = new InMemoryPatientRepository();
    private final InMemoryClinicRepository clinicRepository = new InMemoryClinicRepository();
    private final byte[] renderedPdf = "%PDF-fake".getBytes();
    private final AttendanceDeclarationService attendanceDeclarationService = new AttendanceDeclarationService(
            attendanceDeclarationRepository, patientRepository, clinicRepository,
            (templateName, model) -> renderedPdf);

    private UUID registerPatient() {
        Patient patient = patientRepository.save(Patient.register("12345678901", "Maria Silva", 34, "F"));
        return patient.getId();
    }

    @Test
    void shouldCreateAndRetrieveAnAttendanceDeclaration() {
        UUID patientId = registerPatient();
        CreateAttendanceDeclarationCommand command = new CreateAttendanceDeclarationCommand(
                patientId, null, UUID.randomUUID(), "Dr. João", "123456",
                LocalDate.of(2026, 11, 9), LocalTime.of(8, 0), LocalTime.of(9, 30), "Consulta de rotina");

        AttendanceDeclaration created = attendanceDeclarationService.create(command);

        assertThat(created.getId()).isNotNull();
        assertThat(attendanceDeclarationService.findById(created.getId()).getPatientId()).isEqualTo(patientId);
        assertThat(attendanceDeclarationService.listByPatient(patientId)).hasSize(1);
    }

    @Test
    void shouldFailWhenPatientDoesNotExist() {
        CreateAttendanceDeclarationCommand command = new CreateAttendanceDeclarationCommand(
                UUID.randomUUID(), null, UUID.randomUUID(), "Dr. João", "123456",
                LocalDate.of(2026, 11, 9), LocalTime.of(8, 0), null, null);

        assertThrows(PatientNotFoundException.class, () -> attendanceDeclarationService.create(command));
    }

    @Test
    void shouldThrowWhenAttendanceDeclarationDoesNotExist() {
        assertThrows(AttendanceDeclarationNotFoundException.class,
                () -> attendanceDeclarationService.findById(UUID.randomUUID()));
    }

    @Test
    void shouldGenerateThePdfOfAnExistingAttendanceDeclaration() {
        UUID patientId = registerPatient();
        clinicRepository.save(new Clinic(UUID.randomUUID(), "Clínica Central", null, null));
        AttendanceDeclaration created = attendanceDeclarationService.create(new CreateAttendanceDeclarationCommand(
                patientId, null, UUID.randomUUID(), "Dr. João", "123456",
                LocalDate.of(2026, 11, 9), LocalTime.of(8, 0), null, null));

        byte[] pdf = attendanceDeclarationService.generatePdf(created.getId());

        assertThat(pdf).isEqualTo(renderedPdf);
    }
}
