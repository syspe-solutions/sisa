package br.com.sisa.adapters.inbound.mappers.v1;

import br.com.sisa.adapters.inbound.dto.v1.CreateMedicalCertificateRequest;
import br.com.sisa.adapters.inbound.dto.v1.MedicalCertificateResponse;
import br.com.sisa.application.usecases.document.commands.CreateMedicalCertificateCommand;
import br.com.sisa.domain.account.AuthenticatedUser;
import br.com.sisa.domain.document.MedicalCertificate;

public final class MedicalCertificateWebMapper {

    private MedicalCertificateWebMapper() {
    }

    public static CreateMedicalCertificateCommand toCommand(
            CreateMedicalCertificateRequest request, AuthenticatedUser issuer) {
        return new CreateMedicalCertificateCommand(
                request.patientId(),
                request.visitId(),
                issuer.getId(),
                issuer.getName(),
                issuer.getLicenseNumber(),
                request.reason(),
                request.cidCode(),
                request.restDays(),
                request.restStartDate());
    }

    public static MedicalCertificateResponse toResponse(MedicalCertificate medicalCertificate) {
        return new MedicalCertificateResponse(
                medicalCertificate.getId(),
                medicalCertificate.getPatientId(),
                medicalCertificate.getVisitId(),
                medicalCertificate.getIssuedByName(),
                medicalCertificate.getIssuedByLicenseNumber(),
                medicalCertificate.getReason(),
                medicalCertificate.getCidCode(),
                medicalCertificate.getRestDays(),
                medicalCertificate.getRestStartDate(),
                medicalCertificate.getIssuedAt());
    }
}
