package br.com.sisa.application.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.sisa.application.usecases.document.commands.CreatePrescriptionCommand;
import br.com.sisa.application.usecases.document.commands.MedicationCommand;
import br.com.sisa.domain.clinic.Clinic;
import br.com.sisa.domain.document.Prescription;
import br.com.sisa.domain.document.PrescriptionNotFoundException;
import br.com.sisa.domain.patient.Patient;
import br.com.sisa.domain.patient.PatientNotFoundException;
import br.com.sisa.testsupport.InMemoryClinicRepository;
import br.com.sisa.testsupport.InMemoryPatientRepository;
import br.com.sisa.testsupport.InMemoryPrescriptionRepository;

class PrescriptionServiceTest {

    private final InMemoryPrescriptionRepository prescriptionRepository = new InMemoryPrescriptionRepository();
    private final InMemoryPatientRepository patientRepository = new InMemoryPatientRepository();
    private final InMemoryClinicRepository clinicRepository = new InMemoryClinicRepository();
    private final byte[] renderedPdf = "%PDF-fake".getBytes();
    private final PrescriptionService prescriptionService = new PrescriptionService(
            prescriptionRepository, patientRepository, clinicRepository, (templateName, model) -> renderedPdf);

    private UUID registerPatient() {
        Patient patient = patientRepository.save(Patient.register("12345678901", "Maria Silva", 34, "F"));
        return patient.getId();
    }

    @Test
    void shouldCreateAndRetrieveAPrescription() {
        UUID patientId = registerPatient();
        CreatePrescriptionCommand command = new CreatePrescriptionCommand(
                patientId, null, UUID.randomUUID(), "Dr. João", "123456",
                List.of(new MedicationCommand("Dipirona", "500mg", "8/8h")), "Repouso");

        Prescription created = prescriptionService.create(command);

        assertThat(created.getId()).isNotNull();
        assertThat(prescriptionService.findById(created.getId()).getPatientId()).isEqualTo(patientId);
        assertThat(prescriptionService.listByPatient(patientId)).hasSize(1);
    }

    @Test
    void shouldFailWhenPatientDoesNotExist() {
        CreatePrescriptionCommand command = new CreatePrescriptionCommand(
                UUID.randomUUID(), null, UUID.randomUUID(), "Dr. João", "123456",
                List.of(new MedicationCommand("Dipirona", "500mg", "8/8h")), null);

        assertThrows(PatientNotFoundException.class, () -> prescriptionService.create(command));
    }

    @Test
    void shouldThrowWhenPrescriptionDoesNotExist() {
        assertThrows(PrescriptionNotFoundException.class, () -> prescriptionService.findById(UUID.randomUUID()));
    }

    @Test
    void shouldGenerateThePdfOfAnExistingPrescription() {
        UUID patientId = registerPatient();
        clinicRepository.save(new Clinic(UUID.randomUUID(), "Clínica Central", null, null));
        Prescription created = prescriptionService.create(new CreatePrescriptionCommand(
                patientId, null, UUID.randomUUID(), "Dr. João", "123456",
                List.of(new MedicationCommand("Dipirona", "500mg", "8/8h")), null));

        byte[] pdf = prescriptionService.generatePdf(created.getId());

        assertThat(pdf).isEqualTo(renderedPdf);
    }
}
