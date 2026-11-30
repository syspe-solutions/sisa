package br.com.sisa.application.services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;

import br.com.sisa.application.ports.out.ClinicRepository;
import br.com.sisa.application.ports.out.MedicalCertificateRepository;
import br.com.sisa.application.ports.out.PatientRepository;
import br.com.sisa.application.ports.out.PdfRenderer;
import br.com.sisa.application.usecases.document.CreateMedicalCertificateUseCase;
import br.com.sisa.application.usecases.document.FindMedicalCertificateUseCase;
import br.com.sisa.application.usecases.document.GenerateMedicalCertificatePdfUseCase;
import br.com.sisa.application.usecases.document.ListMedicalCertificatesUseCase;
import br.com.sisa.application.usecases.document.commands.CreateMedicalCertificateCommand;
import br.com.sisa.domain.clinic.Clinic;
import br.com.sisa.domain.clinic.ClinicNotConfiguredException;
import br.com.sisa.domain.document.MedicalCertificate;
import br.com.sisa.domain.document.MedicalCertificateNotFoundException;
import br.com.sisa.domain.patient.Patient;
import br.com.sisa.domain.patient.PatientNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MedicalCertificateService implements CreateMedicalCertificateUseCase, FindMedicalCertificateUseCase,
        ListMedicalCertificatesUseCase, GenerateMedicalCertificatePdfUseCase {

    private final MedicalCertificateRepository medicalCertificateRepository;
    private final PatientRepository patientRepository;
    private final ClinicRepository clinicRepository;
    private final PdfRenderer pdfRenderer;

    @Override
    public MedicalCertificate create(CreateMedicalCertificateCommand command) {
        patientRepository.findById(command.patientId())
                .orElseThrow(() -> new PatientNotFoundException(command.patientId().toString()));
        MedicalCertificate medicalCertificate = MedicalCertificate.issue(
                command.patientId(),
                command.visitId(),
                command.issuedByUserId(),
                command.issuedByName(),
                command.issuedByLicenseNumber(),
                command.reason(),
                command.cidCode(),
                command.restDays(),
                command.restStartDate());
        return medicalCertificateRepository.save(medicalCertificate);
    }

    @Override
    public MedicalCertificate findById(UUID id) {
        return medicalCertificateRepository.findById(id)
                .orElseThrow(() -> new MedicalCertificateNotFoundException(id));
    }

    @Override
    public List<MedicalCertificate> listByPatient(UUID patientId) {
        return medicalCertificateRepository.findByPatientId(patientId);
    }

    @Override
    public byte[] generatePdf(UUID id) {
        MedicalCertificate medicalCertificate = findById(id);
        Patient patient = patientRepository.findById(medicalCertificate.getPatientId())
                .orElseThrow(() -> new PatientNotFoundException(medicalCertificate.getPatientId().toString()));
        Clinic clinic = clinicRepository.find().orElseThrow(ClinicNotConfiguredException::new);

        Map<String, Object> model = new HashMap<>();
        model.put("clinic", clinic);
        model.put("patient", patient);
        model.put("medicalCertificate", medicalCertificate);
        return pdfRenderer.render("medical-certificate", model);
    }
}
