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

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import br.com.sisa.application.ports.out.AccountRepository;
import br.com.sisa.application.usecases.document.CreatePrescriptionUseCase;
import br.com.sisa.application.usecases.document.FindPrescriptionUseCase;
import br.com.sisa.application.usecases.document.GeneratePrescriptionPdfUseCase;
import br.com.sisa.application.usecases.document.ListPrescriptionsUseCase;
import br.com.sisa.domain.document.Medication;
import br.com.sisa.domain.document.Prescription;
import br.com.sisa.domain.document.PrescriptionNotFoundException;
import br.com.sisa.infrastructure.security.SecurityConfig;

@WebMvcTest(PrescriptionController.class)
@Import(SecurityConfig.class)
class PrescriptionControllerTest {

    @MockitoBean
    private AccountRepository accountRepository;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreatePrescriptionUseCase createPrescriptionUseCase;

    @MockitoBean
    private FindPrescriptionUseCase findPrescriptionUseCase;

    @MockitoBean
    private ListPrescriptionsUseCase listPrescriptionsUseCase;

    @MockitoBean
    private GeneratePrescriptionPdfUseCase generatePrescriptionPdfUseCase;

    @Test
    void shouldCreatePrescriptionAndReturn201() throws Exception {
        UUID patientId = UUID.randomUUID();
        Prescription prescription = Prescription.issue(patientId, null, UUID.randomUUID(), "Dr. João", "123456",
                List.of(new Medication("Dipirona", "500mg", "8/8h")), "Repouso");
        given(createPrescriptionUseCase.create(any())).willReturn(prescription);

        mockMvc.perform(post("/api/v1/prescriptions").with(csrf()).with(signedInAs(accountRepository, "medicina"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "patientId": "%s",
                                  "medications": [
                                    {"name": "Dipirona", "dosage": "500mg", "instructions": "8/8h"}
                                  ],
                                  "instructions": "Repouso"
                                }
                                """.formatted(patientId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.patientId").value(patientId.toString()))
                .andExpect(jsonPath("$.medications[0].name").value("Dipirona"));
    }

    @Test
    void shouldReturn400WhenRequestIsInvalid() throws Exception {
        mockMvc.perform(post("/api/v1/prescriptions").with(csrf()).with(signedInAs(accountRepository, "medicina"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn404WhenPrescriptionDoesNotExist() throws Exception {
        UUID id = UUID.randomUUID();
        given(findPrescriptionUseCase.findById(id)).willThrow(new PrescriptionNotFoundException(id));

        mockMvc.perform(get("/api/v1/prescriptions/" + id).with(signedInAs(accountRepository, "medicina")))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldKeepPrescriptionsAwayFromReception() throws Exception {
        mockMvc.perform(get("/api/v1/prescriptions/" + UUID.randomUUID())
                        .with(signedInAs(accountRepository, "recepcao")))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldDownloadThePrescriptionPdf() throws Exception {
        UUID id = UUID.randomUUID();
        byte[] pdf = "%PDF-fake".getBytes();
        given(generatePrescriptionPdfUseCase.generatePdf(id)).willReturn(pdf);

        mockMvc.perform(get("/api/v1/prescriptions/" + id + "/pdf").with(signedInAs(accountRepository, "medicina")))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(content().bytes(pdf));
    }
}
