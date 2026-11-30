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

import br.com.sisa.adapters.inbound.dto.v1.AttendanceDeclarationResponse;
import br.com.sisa.adapters.inbound.dto.v1.CreateAttendanceDeclarationRequest;
import br.com.sisa.adapters.inbound.mappers.v1.AttendanceDeclarationWebMapper;
import br.com.sisa.application.usecases.document.CreateAttendanceDeclarationUseCase;
import br.com.sisa.application.usecases.document.FindAttendanceDeclarationUseCase;
import br.com.sisa.application.usecases.document.GenerateAttendanceDeclarationPdfUseCase;
import br.com.sisa.application.usecases.document.ListAttendanceDeclarationsUseCase;
import br.com.sisa.domain.account.AuthenticatedUser;
import br.com.sisa.domain.document.AttendanceDeclaration;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(ApiV1.PREFIX + "/attendance-declarations")
@RequiredArgsConstructor
public class AttendanceDeclarationController {

    private final CreateAttendanceDeclarationUseCase createAttendanceDeclarationUseCase;
    private final FindAttendanceDeclarationUseCase findAttendanceDeclarationUseCase;
    private final ListAttendanceDeclarationsUseCase listAttendanceDeclarationsUseCase;
    private final GenerateAttendanceDeclarationPdfUseCase generateAttendanceDeclarationPdfUseCase;

    @PostMapping
    public ResponseEntity<AttendanceDeclarationResponse> create(
            @CurrentUser AuthenticatedUser issuer, @Valid @RequestBody CreateAttendanceDeclarationRequest request) {
        AttendanceDeclaration attendanceDeclaration = createAttendanceDeclarationUseCase.create(
                AttendanceDeclarationWebMapper.toCommand(request, issuer));
        return ResponseEntity
                .created(URI.create(ApiV1.PREFIX + "/attendance-declarations/" + attendanceDeclaration.getId()))
                .body(AttendanceDeclarationWebMapper.toResponse(attendanceDeclaration));
    }

    @GetMapping("/{id}")
    public AttendanceDeclarationResponse findById(@PathVariable UUID id) {
        return AttendanceDeclarationWebMapper.toResponse(findAttendanceDeclarationUseCase.findById(id));
    }

    @GetMapping("/by-patient/{patientId}")
    public List<AttendanceDeclarationResponse> listByPatient(@PathVariable UUID patientId) {
        return listAttendanceDeclarationsUseCase.listByPatient(patientId).stream()
                .map(AttendanceDeclarationWebMapper::toResponse)
                .toList();
    }

    @GetMapping(value = "/{id}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> pdf(@PathVariable UUID id) {
        byte[] pdf = generateAttendanceDeclarationPdfUseCase.generatePdf(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"declaracao-" + id + ".pdf\"")
                .body(pdf);
    }
}
