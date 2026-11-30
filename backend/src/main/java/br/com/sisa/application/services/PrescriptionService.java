package br.com.sisa.application.services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;

import br.com.sisa.application.ports.out.ClinicRepository;
import br.com.sisa.application.ports.out.PatientRepository;
import br.com.sisa.application.ports.out.PdfRenderer;
import br.com.sisa.application.ports.out.PrescriptionRepository;
import br.com.sisa.application.usecases.document.CreatePrescriptionUseCase;
import br.com.sisa.application.usecases.document.FindPrescriptionUseCase;
import br.com.sisa.application.usecases.document.GeneratePrescriptionPdfUseCase;
import br.com.sisa.application.usecases.document.ListPrescriptionsUseCase;
import br.com.sisa.application.usecases.document.commands.CreatePrescriptionCommand;
import br.com.sisa.application.usecases.document.commands.MedicationCommand;
import br.com.sisa.domain.clinic.Clinic;
import br.com.sisa.domain.clinic.ClinicNotConfiguredException;
import br.com.sisa.domain.document.Medication;
import br.com.sisa.domain.document.Prescription;
import br.com.sisa.domain.document.PrescriptionNotFoundException;
import br.com.sisa.domain.patient.Patient;
import br.com.sisa.domain.patient.PatientNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PrescriptionService implements CreatePrescriptionUseCase, FindPrescriptionUseCase,
        ListPrescriptionsUseCase, GeneratePrescriptionPdfUseCase {

    private final PrescriptionRepository prescriptionRepository;
    private final PatientRepository patientRepository;
    private final ClinicRepository clinicRepository;
    private final PdfRenderer pdfRenderer;

    @Override
    public Prescription create(CreatePrescriptionCommand command) {
        patientRepository.findById(command.patientId())
                .orElseThrow(() -> new PatientNotFoundException(command.patientId().toString()));
        List<Medication> medications = command.medications().stream()
                .map(this::toMedication)
                .toList();
        Prescription prescription = Prescription.issue(
                command.patientId(),
                command.visitId(),
                command.issuedByUserId(),
                command.issuedByName(),
                command.issuedByLicenseNumber(),
                medications,
                command.instructions());
        return prescriptionRepository.save(prescription);
    }

    private Medication toMedication(MedicationCommand medicationCommand) {
        return new Medication(medicationCommand.name(), medicationCommand.dosage(), medicationCommand.instructions());
    }

    @Override
    public Prescription findById(UUID id) {
        return prescriptionRepository.findById(id)
                .orElseThrow(() -> new PrescriptionNotFoundException(id));
    }

    @Override
    public List<Prescription> listByPatient(UUID patientId) {
        return prescriptionRepository.findByPatientId(patientId);
    }

    @Override
    public byte[] generatePdf(UUID id) {
        Prescription prescription = findById(id);
        Patient patient = patientRepository.findById(prescription.getPatientId())
                .orElseThrow(() -> new PatientNotFoundException(prescription.getPatientId().toString()));
        Clinic clinic = clinicRepository.find().orElseThrow(ClinicNotConfiguredException::new);

        Map<String, Object> model = new HashMap<>();
        model.put("clinic", clinic);
        model.put("patient", patient);
        model.put("prescription", prescription);
        return pdfRenderer.render("prescription", model);
    }
}
