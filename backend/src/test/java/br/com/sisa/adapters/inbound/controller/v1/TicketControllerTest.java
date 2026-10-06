package br.com.sisa.adapters.inbound.controller.v1;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import br.com.sisa.application.ports.out.AccountRepository;
import br.com.sisa.application.usecases.reception.IssueTicketUseCase;
import br.com.sisa.application.usecases.reception.TicketDetails;
import br.com.sisa.domain.reception.ServiceType;
import br.com.sisa.domain.reception.ServiceTypeNotFoundException;
import br.com.sisa.domain.reception.TicketLimitReachedException;
import br.com.sisa.domain.reception.Visit;
import br.com.sisa.infrastructure.security.SecurityConfig;

@WebMvcTest(TicketController.class)
@Import(SecurityConfig.class)
class TicketControllerTest {

    // Needed by the security slice, which re-reads the signed-in user on every request.
    @MockitoBean
    private AccountRepository accountRepository;

    @MockitoBean
    private IssueTicketUseCase issueTicketUseCase;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldIssueTicketAndReturn201WithoutAuthentication() throws Exception {
        ServiceType serviceType = new ServiceType(UUID.randomUUID(), "CG", "Clínico Geral");
        Visit ticket = Visit.issueTicket(serviceType.id(), "042", LocalDateTime.now());
        given(issueTicketUseCase.issue(any())).willReturn(new TicketDetails(ticket, serviceType));

        mockMvc.perform(post("/api/v1/tickets").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"serviceTypeCode\": \"CG\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("042"))
                .andExpect(jsonPath("$.serviceTypeName").value("Clínico Geral"))
                .andExpect(jsonPath("$.issuedAt").exists());
    }

    @Test
    void shouldReturn400WhenServiceTypeIsMissing() throws Exception {
        mockMvc.perform(post("/api/v1/tickets").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn404WhenServiceTypeDoesNotExist() throws Exception {
        given(issueTicketUseCase.issue(any())).willThrow(new ServiceTypeNotFoundException("XYZ"));

        mockMvc.perform(post("/api/v1/tickets").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"serviceTypeCode\": \"XYZ\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn409WhenDailyLimitIsReached() throws Exception {
        given(issueTicketUseCase.issue(any())).willThrow(new TicketLimitReachedException());

        mockMvc.perform(post("/api/v1/tickets").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"serviceTypeCode\": \"CG\"}"))
                .andExpect(status().isConflict());
    }
}
