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
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import br.com.sisa.application.ports.out.AccountRepository;
import br.com.sisa.application.usecases.document.CreateMedicalCertificateUseCase;
import br.com.sisa.application.usecases.document.FindMedicalCertificateUseCase;
import br.com.sisa.application.usecases.document.GenerateMedicalCertificatePdfUseCase;
import br.com.sisa.application.usecases.document.ListMedicalCertificatesUseCase;
import br.com.sisa.domain.document.MedicalCertificate;
import br.com.sisa.domain.document.MedicalCertificateNotFoundException;
import br.com.sisa.infrastructure.security.SecurityConfig;

@WebMvcTest(MedicalCertificateController.class)
@Import(SecurityConfig.class)
class MedicalCertificateControllerTest {

    @MockitoBean
    private AccountRepository accountRepository;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateMedicalCertificateUseCase createMedicalCertificateUseCase;

    @MockitoBean
    private FindMedicalCertificateUseCase findMedicalCertificateUseCase;

    @MockitoBean
    private ListMedicalCertificatesUseCase listMedicalCertificatesUseCase;

    @MockitoBean
    private GenerateMedicalCertificatePdfUseCase generateMedicalCertificatePdfUseCase;

    @Test
    void shouldCreateMedicalCertificateAndReturn201() throws Exception {
        UUID patientId = UUID.randomUUID();
        MedicalCertificate medicalCertificate = MedicalCertificate.issue(patientId, null, UUID.randomUUID(),
                "Dr. João", "123456", "Gripe", null, 3, LocalDate.of(2026, 11, 9));
        given(createMedicalCertificateUseCase.create(any())).willReturn(medicalCertificate);

        mockMvc.perform(post("/api/v1/medical-certificates").with(csrf())
                        .with(signedInAs(accountRepository, "medicina"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "patientId": "%s",
                                  "reason": "Gripe",
                                  "restDays": 3,
                                  "restStartDate": "2026-11-09"
                                }
                                """.formatted(patientId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.patientId").value(patientId.toString()))
                .andExpect(jsonPath("$.restDays").value(3));
    }

    @Test
    void shouldReturn400WhenRequestIsInvalid() throws Exception {
        mockMvc.perform(post("/api/v1/medical-certificates").with(csrf())
                        .with(signedInAs(accountRepository, "medicina"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn404WhenMedicalCertificateDoesNotExist() throws Exception {
        UUID id = UUID.randomUUID();
        given(findMedicalCertificateUseCase.findById(id)).willThrow(new MedicalCertificateNotFoundException(id));

        mockMvc.perform(get("/api/v1/medical-certificates/" + id).with(signedInAs(accountRepository, "medicina")))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldKeepMedicalCertificatesAwayFromReception() throws Exception {
        mockMvc.perform(get("/api/v1/medical-certificates/" + UUID.randomUUID())
                        .with(signedInAs(accountRepository, "recepcao")))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldDownloadTheMedicalCertificatePdf() throws Exception {
        UUID id = UUID.randomUUID();
        byte[] pdf = "%PDF-fake".getBytes();
        given(generateMedicalCertificatePdfUseCase.generatePdf(id)).willReturn(pdf);

        mockMvc.perform(get("/api/v1/medical-certificates/" + id + "/pdf")
                        .with(signedInAs(accountRepository, "medicina")))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(content().bytes(pdf));
    }
}
