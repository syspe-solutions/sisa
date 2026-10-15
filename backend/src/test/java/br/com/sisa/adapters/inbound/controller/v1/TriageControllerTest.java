package br.com.sisa.adapters.inbound.controller.v1;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static br.com.sisa.testsupport.Sessions.signedInAs;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import br.com.sisa.infrastructure.security.SecurityConfig;
import br.com.sisa.application.ports.out.AccountRepository;
import br.com.sisa.application.usecases.triage.CreateTriageUseCase;
import br.com.sisa.application.usecases.triage.FindTriageUseCase;
import br.com.sisa.application.usecases.triage.ListTriagesUseCase;
import br.com.sisa.domain.triage.Triage;
import br.com.sisa.domain.triage.TriageColor;
import br.com.sisa.domain.triage.TriageNotFoundException;

@WebMvcTest(TriageController.class)
@Import(SecurityConfig.class)
class TriageControllerTest {

    // Needed by the security slice, which re-reads the signed-in user on every request.
    @MockitoBean
    private AccountRepository accountRepository;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateTriageUseCase createTriageUseCase;

    @MockitoBean
    private FindTriageUseCase findTriageUseCase;

    @MockitoBean
    private ListTriagesUseCase listTriagesUseCase;

    @Test
    void shouldCreateTriageAndReturn201() throws Exception {
        UUID visitId = UUID.randomUUID();
        Triage triage = Triage.classify(visitId, "Dor abdominal intensa", TriageColor.ORANGE, "Dor Abdominal",
                "Enf. João", "123456");
        given(createTriageUseCase.create(any())).willReturn(triage);

        mockMvc.perform(post("/api/v1/triages").with(csrf()).with(signedInAs(accountRepository, "enfermagem"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "visitId": "%s",
                                  "chiefComplaint": "Dor abdominal intensa",
                                  "riskColor": "ORANGE",
                                  "flowchart": "Dor Abdominal",
                                  "practitionerName": "Enf. João",
                                  "practitionerLicenseNumber": "123456"
                                }
                                """.formatted(visitId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.visitId").value(visitId.toString()))
                .andExpect(jsonPath("$.riskColor").value("ORANGE"));
    }

    @Test
    void shouldReturn400WhenRequestIsInvalid() throws Exception {
        mockMvc.perform(post("/api/v1/triages").with(csrf()).with(signedInAs(accountRepository, "enfermagem"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn404WhenTriageDoesNotExist() throws Exception {
        UUID id = UUID.randomUUID();
        given(findTriageUseCase.findById(id)).willThrow(new TriageNotFoundException(id));

        mockMvc.perform(get("/api/v1/triages/" + id).with(signedInAs(accountRepository, "enfermagem")))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldFindTheTriageOfAVisitForADoctor() throws Exception {
        UUID visitId = UUID.randomUUID();
        Triage triage = Triage.classify(visitId, "Dor", TriageColor.RED, "Dor Torácica", "Enf. Ana", "123456");
        given(findTriageUseCase.findByVisitId(visitId)).willReturn(triage);

        mockMvc.perform(get("/api/v1/triages/by-visit/" + visitId).with(signedInAs(accountRepository, "medicina")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.riskColor").value("RED"))
                .andExpect(jsonPath("$.chiefComplaint").value("Dor"));
    }

    @Test
    void shouldReturn404WhenTheVisitWasNotTriaged() throws Exception {
        UUID visitId = UUID.randomUUID();
        given(findTriageUseCase.findByVisitId(visitId)).willThrow(TriageNotFoundException.forVisit(visitId));

        mockMvc.perform(get("/api/v1/triages/by-visit/" + visitId).with(signedInAs(accountRepository, "medicina")))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldKeepTriagesAwayFromReception() throws Exception {
        mockMvc.perform(get("/api/v1/triages/by-visit/" + UUID.randomUUID())
                        .with(signedInAs(accountRepository, "recepcao")))
                .andExpect(status().isForbidden());
    }
}
