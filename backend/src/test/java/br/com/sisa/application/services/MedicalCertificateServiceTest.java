package br.com.sisa.application.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.sisa.application.usecases.document.commands.CreateMedicalCertificateCommand;
import br.com.sisa.domain.clinic.Clinic;
import br.com.sisa.domain.document.MedicalCertificate;
import br.com.sisa.domain.document.MedicalCertificateNotFoundException;
import br.com.sisa.domain.patient.Patient;
import br.com.sisa.domain.patient.PatientNotFoundException;
import br.com.sisa.testsupport.InMemoryClinicRepository;
import br.com.sisa.testsupport.InMemoryMedicalCertificateRepository;
import br.com.sisa.testsupport.InMemoryPatientRepository;

class MedicalCertificateServiceTest {

    private final InMemoryMedicalCertificateRepository medicalCertificateRepository =
            new InMemoryMedicalCertificateRepository();
    private final InMemoryPatientRepository patientRepository = new InMemoryPatientRepository();
    private final InMemoryClinicRepository clinicRepository = new InMemoryClinicRepository();
    private final byte[] renderedPdf = "%PDF-fake".getBytes();
    private final MedicalCertificateService medicalCertificateService = new MedicalCertificateService(
            medicalCertificateRepository, patientRepository, clinicRepository, (templateName, model) -> renderedPdf);

    private UUID registerPatient() {
        Patient patient = patientRepository.save(Patient.register("12345678901", "Maria Silva", 34, "F"));
        return patient.getId();
    }

    @Test
    void shouldCreateAndRetrieveAMedicalCertificate() {
        UUID patientId = registerPatient();
        CreateMedicalCertificateCommand command = new CreateMedicalCertificateCommand(
                patientId, null, UUID.randomUUID(), "Dr. João", "123456",
                "Gripe", null, 3, LocalDate.of(2026, 11, 9));

        MedicalCertificate created = medicalCertificateService.create(command);

        assertThat(created.getId()).isNotNull();
        assertThat(medicalCertificateService.findById(created.getId()).getPatientId()).isEqualTo(patientId);
        assertThat(medicalCertificateService.listByPatient(patientId)).hasSize(1);
    }

    @Test
    void shouldFailWhenPatientDoesNotExist() {
        CreateMedicalCertificateCommand command = new CreateMedicalCertificateCommand(
                UUID.randomUUID(), null, UUID.randomUUID(), "Dr. João", "123456",
                "Gripe", null, 3, LocalDate.of(2026, 11, 9));

        assertThrows(PatientNotFoundException.class, () -> medicalCertificateService.create(command));
    }

    @Test
    void shouldThrowWhenMedicalCertificateDoesNotExist() {
        assertThrows(MedicalCertificateNotFoundException.class,
                () -> medicalCertificateService.findById(UUID.randomUUID()));
    }

    @Test
    void shouldGenerateThePdfOfAnExistingMedicalCertificate() {
        UUID patientId = registerPatient();
        clinicRepository.save(new Clinic(UUID.randomUUID(), "Clínica Central", null, null));
        MedicalCertificate created = medicalCertificateService.create(new CreateMedicalCertificateCommand(
                patientId, null, UUID.randomUUID(), "Dr. João", "123456",
                "Gripe", null, 3, LocalDate.of(2026, 11, 9)));

        byte[] pdf = medicalCertificateService.generatePdf(created.getId());

        assertThat(pdf).isEqualTo(renderedPdf);
    }
}
