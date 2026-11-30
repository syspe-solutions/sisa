package br.com.sisa.adapters.inbound.controller.v1;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static br.com.sisa.testsupport.Sessions.signedInAs;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import br.com.sisa.application.ports.out.AccountRepository;
import br.com.sisa.application.usecases.document.CreateAttendanceDeclarationUseCase;
import br.com.sisa.application.usecases.document.FindAttendanceDeclarationUseCase;
import br.com.sisa.application.usecases.document.GenerateAttendanceDeclarationPdfUseCase;
import br.com.sisa.application.usecases.document.ListAttendanceDeclarationsUseCase;
import br.com.sisa.domain.document.AttendanceDeclaration;
import br.com.sisa.domain.document.AttendanceDeclarationNotFoundException;
import br.com.sisa.infrastructure.security.SecurityConfig;

@WebMvcTest(AttendanceDeclarationController.class)
@Import(SecurityConfig.class)
class AttendanceDeclarationControllerTest {

    @MockitoBean
    private AccountRepository accountRepository;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateAttendanceDeclarationUseCase createAttendanceDeclarationUseCase;

    @MockitoBean
    private FindAttendanceDeclarationUseCase findAttendanceDeclarationUseCase;

    @MockitoBean
    private ListAttendanceDeclarationsUseCase listAttendanceDeclarationsUseCase;

    @MockitoBean
    private GenerateAttendanceDeclarationPdfUseCase generateAttendanceDeclarationPdfUseCase;

    @Test
    void shouldCreateAttendanceDeclarationAndReturn201() throws Exception {
        UUID patientId = UUID.randomUUID();
        AttendanceDeclaration attendanceDeclaration = AttendanceDeclaration.issue(patientId, null, UUID.randomUUID(),
                "Dr. João", "123456", LocalDate.of(2026, 11, 9), LocalTime.of(8, 0), LocalTime.of(9, 0), "Consulta");
        given(createAttendanceDeclarationUseCase.create(any())).willReturn(attendanceDeclaration);

        mockMvc.perform(post("/api/v1/attendance-declarations").with(csrf())
                        .with(signedInAs(accountRepository, "medicina"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "patientId": "%s",
                                  "attendanceDate": "2026-11-09",
                                  "attendanceStartTime": "08:00:00",
                                  "attendanceEndTime": "09:00:00",
                                  "purpose": "Consulta"
                                }
                                """.formatted(patientId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.patientId").value(patientId.toString()))
                .andExpect(jsonPath("$.purpose").value("Consulta"));
    }

    @Test
    void shouldReturn400WhenRequestIsInvalid() throws Exception {
        mockMvc.perform(post("/api/v1/attendance-declarations").with(csrf())
                        .with(signedInAs(accountRepository, "medicina"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn404WhenAttendanceDeclarationDoesNotExist() throws Exception {
        UUID id = UUID.randomUUID();
        given(findAttendanceDeclarationUseCase.findById(id))
                .willThrow(new AttendanceDeclarationNotFoundException(id));

        mockMvc.perform(get("/api/v1/attendance-declarations/" + id).with(signedInAs(accountRepository, "medicina")))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldKeepAttendanceDeclarationsAwayFromReception() throws Exception {
        mockMvc.perform(get("/api/v1/attendance-declarations/" + UUID.randomUUID())
                        .with(signedInAs(accountRepository, "recepcao")))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldDownloadTheAttendanceDeclarationPdf() throws Exception {
        UUID id = UUID.randomUUID();
        byte[] pdf = "%PDF-fake".getBytes();
        given(generateAttendanceDeclarationPdfUseCase.generatePdf(id)).willReturn(pdf);

        mockMvc.perform(get("/api/v1/attendance-declarations/" + id + "/pdf")
                        .with(signedInAs(accountRepository, "medicina")))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(content().bytes(pdf));
    }
}
