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

import br.com.sisa.adapters.inbound.dto.v1.CreatePrescriptionRequest;
import br.com.sisa.adapters.inbound.dto.v1.PrescriptionResponse;
import br.com.sisa.adapters.inbound.mappers.v1.PrescriptionWebMapper;
import br.com.sisa.application.usecases.document.CreatePrescriptionUseCase;
import br.com.sisa.application.usecases.document.FindPrescriptionUseCase;
import br.com.sisa.application.usecases.document.GeneratePrescriptionPdfUseCase;
import br.com.sisa.application.usecases.document.ListPrescriptionsUseCase;
import br.com.sisa.domain.account.AuthenticatedUser;
import br.com.sisa.domain.document.Prescription;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(ApiV1.PREFIX + "/prescriptions")
@RequiredArgsConstructor
public class PrescriptionController {

    private final CreatePrescriptionUseCase createPrescriptionUseCase;
    private final FindPrescriptionUseCase findPrescriptionUseCase;
    private final ListPrescriptionsUseCase listPrescriptionsUseCase;
    private final GeneratePrescriptionPdfUseCase generatePrescriptionPdfUseCase;

    @PostMapping
    public ResponseEntity<PrescriptionResponse> create(
            @CurrentUser AuthenticatedUser issuer, @Valid @RequestBody CreatePrescriptionRequest request) {
        Prescription prescription = createPrescriptionUseCase.create(PrescriptionWebMapper.toCommand(request, issuer));
        return ResponseEntity
                .created(URI.create(ApiV1.PREFIX + "/prescriptions/" + prescription.getId()))
                .body(PrescriptionWebMapper.toResponse(prescription));
    }

    @GetMapping("/{id}")
    public PrescriptionResponse findById(@PathVariable UUID id) {
        return PrescriptionWebMapper.toResponse(findPrescriptionUseCase.findById(id));
    }

    @GetMapping("/by-patient/{patientId}")
    public List<PrescriptionResponse> listByPatient(@PathVariable UUID patientId) {
        return listPrescriptionsUseCase.listByPatient(patientId).stream()
                .map(PrescriptionWebMapper::toResponse)
                .toList();
    }

    @GetMapping(value = "/{id}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> pdf(@PathVariable UUID id) {
        byte[] pdf = generatePrescriptionPdfUseCase.generatePdf(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"receita-" + id + ".pdf\"")
                .body(pdf);
    }
}
