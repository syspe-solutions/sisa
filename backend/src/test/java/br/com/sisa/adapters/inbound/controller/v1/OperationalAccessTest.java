package br.com.sisa.adapters.inbound.controller.v1;

import static br.com.sisa.testsupport.Sessions.signedInAs;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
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
import br.com.sisa.application.usecases.caller.CallUseCase;
import br.com.sisa.application.usecases.reception.CalledPanelList;
import br.com.sisa.application.usecases.reception.CalledPanelUseCase;
import br.com.sisa.application.usecases.reception.CreateVisitUseCase;
import br.com.sisa.application.usecases.reception.FindVisitUseCase;
import br.com.sisa.application.usecases.reception.IssueTicketUseCase;
import br.com.sisa.application.usecases.reception.ListVisitsUseCase;
import br.com.sisa.application.usecases.reception.TicketDetails;
import br.com.sisa.application.usecases.reception.VisitDetails;
import br.com.sisa.application.usecases.triage.CreateTriageUseCase;
import br.com.sisa.application.usecases.triage.FindTriageUseCase;
import br.com.sisa.application.usecases.triage.ListTriagesUseCase;
import br.com.sisa.domain.reception.ServiceType;
import br.com.sisa.domain.reception.Visit;
import br.com.sisa.infrastructure.security.SecurityConfig;

/** Which sector may use which operational screen, and which endpoints stay public (totem, TV panel). */
@WebMvcTest({ReceptionController.class, TriageController.class, CallerController.class, TicketController.class})
@Import({SecurityConfig.class, CalledPanelSseBroadcaster.class})
class OperationalAccessTest {

    @MockitoBean
    private AccountRepository accountRepository;

    @MockitoBean
    private CreateVisitUseCase createVisitUseCase;

    @MockitoBean
    private FindVisitUseCase findVisitUseCase;

    @MockitoBean
    private ListVisitsUseCase listVisitsUseCase;

    @MockitoBean
    private CreateTriageUseCase createTriageUseCase;

    @MockitoBean
    private FindTriageUseCase findTriageUseCase;

    @MockitoBean
    private ListTriagesUseCase listTriagesUseCase;

    @MockitoBean
    private CallUseCase callUseCase;

    @MockitoBean
    private CalledPanelUseCase calledPanelUseCase;

    @MockitoBean
    private IssueTicketUseCase issueTicketUseCase;

    @Autowired
    private MockMvc mockMvc;

    private static final String RECEPTION_JSON = """
            {"code":"001","cpf":"12345678901","patientName":"Maria","age":30,"sex":"feminino","serviceTypeCode":"CG"}
            """;
    private static final String TRIAGE_JSON = """
            {"visitId":"%s","chiefComplaint":"dor","riskColor":"RED","flowchart":"Dor Torácica",
             "practitionerName":"Camila","practitionerLicenseNumber":"COREN 1"}
            """.formatted(UUID.randomUUID());

    @Test
    void shouldKeepTheTotemAndTheWaitingRoomPanelPublic() throws Exception {
        ServiceType type = new ServiceType(UUID.randomUUID(), "CG", "Clínico Geral");
        given(issueTicketUseCase.issue(any()))
                .willReturn(new TicketDetails(Visit.issueTicket(type.id(), "001", LocalDateTime.now()), type));
        given(calledPanelUseCase.panel()).willReturn(List.of());

        mockMvc.perform(post("/api/v1/tickets").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"serviceTypeCode\":\"CG\"}")).andExpect(status().isCreated());
        mockMvc.perform(get("/api/v1/calleds/panel")).andExpect(status().isOk());
    }

    @Test
    void shouldRequireLoginForReceptionTriageAndCalls() throws Exception {
        mockMvc.perform(get("/api/v1/receptions")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/v1/receptions").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(RECEPTION_JSON)).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/triages")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/v1/calleds/CG/next").with(csrf())).andExpect(status().isUnauthorized());
    }

    @Test
    void shouldLetOnlyReceptionAndAdminsIssueFichas() throws Exception {
        Visit visit = Visit.checkIn(UUID.randomUUID(), UUID.randomUUID(), "001", LocalDateTime.now());
        given(createVisitUseCase.create(any())).willReturn(new VisitDetails(visit, "Maria", 30, "feminino"));

        for (String authority : List.of("recepcao", "admin")) {
            mockMvc.perform(post("/api/v1/receptions").with(csrf()).with(signedInAs(accountRepository, authority))
                            .contentType(MediaType.APPLICATION_JSON).content(RECEPTION_JSON))
                    .andExpect(status().isCreated());
        }
        for (String authority : List.of("enfermagem", "medicina")) {
            mockMvc.perform(post("/api/v1/receptions").with(csrf()).with(signedInAs(accountRepository, authority))
                            .contentType(MediaType.APPLICATION_JSON).content(RECEPTION_JSON))
                    .andExpect(status().isForbidden());
        }
    }

    @Test
    void shouldLetClinicalStaffLookUpFichasButNotEmitThem() throws Exception {
        given(listVisitsUseCase.list()).willReturn(List.of());

        for (String authority : List.of("recepcao", "enfermagem", "medicina", "admin")) {
            mockMvc.perform(get("/api/v1/receptions").with(signedInAs(accountRepository, authority)))
                    .andExpect(status().isOk());
        }
        mockMvc.perform(get("/api/v1/receptions").with(signedInAs(accountRepository))).andExpect(status().isForbidden());
    }

    @Test
    void shouldKeepTriageForNursingAndKeepReceptionOut() throws Exception {
        given(listTriagesUseCase.list()).willReturn(List.of());

        mockMvc.perform(get("/api/v1/triages").with(signedInAs(accountRepository, "enfermagem")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/triages").with(signedInAs(accountRepository, "medicina")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/triages").with(signedInAs(accountRepository, "recepcao")))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/triages").with(csrf()).with(signedInAs(accountRepository, "medicina"))
                        .contentType(MediaType.APPLICATION_JSON).content(TRIAGE_JSON))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/triages").with(csrf()).with(signedInAs(accountRepository, "recepcao"))
                        .contentType(MediaType.APPLICATION_JSON).content(TRIAGE_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldLetStaffCallPatientsButNotPeopleWithoutARole() throws Exception {
        given(callUseCase.callNext(anyString(), any())).willReturn(new CalledPanelList("001", "Clínico Geral", "Maria"));

        mockMvc.perform(post("/api/v1/calleds/CG/next").with(csrf()).with(signedInAs(accountRepository, "enfermagem")))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/calleds/CG/next").with(csrf()).with(signedInAs(accountRepository)))
                .andExpect(status().isForbidden());
    }
}
