package br.com.sisa.adapters.inbound.controller.v1;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.sisa.adapters.inbound.dto.v1.CreateMedicalCertificateRequest;
import br.com.sisa.adapters.inbound.dto.v1.MedicalCertificateResponse;
import br.com.sisa.adapters.inbound.mappers.v1.MedicalCertificateWebMapper;
import br.com.sisa.application.usecases.document.CreateMedicalCertificateUseCase;
import br.com.sisa.application.usecases.document.FindMedicalCertificateUseCase;
import br.com.sisa.application.usecases.document.GenerateMedicalCertificatePdfUseCase;
import br.com.sisa.application.usecases.document.ListMedicalCertificatesUseCase;
import br.com.sisa.domain.account.AuthenticatedUser;
import br.com.sisa.domain.document.MedicalCertificate;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(ApiV1.PREFIX + "/medical-certificates")
@RequiredArgsConstructor
public class MedicalCertificateController {

    private final CreateMedicalCertificateUseCase createMedicalCertificateUseCase;
    private final FindMedicalCertificateUseCase findMedicalCertificateUseCase;
    private final ListMedicalCertificatesUseCase listMedicalCertificatesUseCase;
    private final GenerateMedicalCertificatePdfUseCase generateMedicalCertificatePdfUseCase;

    @PostMapping
    public ResponseEntity<MedicalCertificateResponse> create(
            @CurrentUser AuthenticatedUser issuer, @Valid @RequestBody CreateMedicalCertificateRequest request) {
        MedicalCertificate medicalCertificate =
                createMedicalCertificateUseCase.create(MedicalCertificateWebMapper.toCommand(request, issuer));
        return ResponseEntity
                .created(URI.create(ApiV1.PREFIX + "/medical-certificates/" + medicalCertificate.getId()))
                .body(MedicalCertificateWebMapper.toResponse(medicalCertificate));
    }

    @GetMapping("/{id}")
    public MedicalCertificateResponse findById(@PathVariable UUID id) {
        return MedicalCertificateWebMapper.toResponse(findMedicalCertificateUseCase.findById(id));
    }

    @GetMapping("/by-patient/{patientId}")
    public List<MedicalCertificateResponse> listByPatient(@PathVariable UUID patientId) {
        return listMedicalCertificatesUseCase.listByPatient(patientId).stream()
                .map(MedicalCertificateWebMapper::toResponse)
                .toList();
    }

    @GetMapping(value = "/{id}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> pdf(@PathVariable UUID id) {
        byte[] pdf = generateMedicalCertificatePdfUseCase.generatePdf(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"atestado-" + id + ".pdf\"")
                .body(pdf);
    }
}
