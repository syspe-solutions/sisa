package br.com.sisa.adapters.inbound.controller.v1;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static br.com.sisa.testsupport.Sessions.signedInAs;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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

import br.com.sisa.infrastructure.security.SecurityConfig;
import br.com.sisa.application.ports.out.AccountRepository;
import br.com.sisa.application.usecases.reception.CreateVisitUseCase;
import br.com.sisa.application.usecases.reception.FindVisitUseCase;
import br.com.sisa.application.usecases.reception.ListVisitsUseCase;
import br.com.sisa.application.usecases.reception.VisitDetails;
import br.com.sisa.domain.reception.Visit;
import br.com.sisa.domain.reception.VisitNotFoundException;

@WebMvcTest(ReceptionController.class)
@Import(SecurityConfig.class)
class ReceptionControllerTest {

    // Needed by the security slice, which re-reads the signed-in user on every request.
    @MockitoBean
    private AccountRepository accountRepository;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateVisitUseCase createVisitUseCase;

    @MockitoBean
    private FindVisitUseCase findVisitUseCase;

    @MockitoBean
    private ListVisitsUseCase listVisitsUseCase;

    @Test
    void shouldCreateVisitAndReturn201() throws Exception {
        Visit visit = Visit.checkIn(UUID.randomUUID(), UUID.randomUUID(), "001", LocalDateTime.now());
        given(createVisitUseCase.create(any())).willReturn(new VisitDetails(visit, "Maria Silva", 34, "F"));

        mockMvc.perform(post("/api/v1/receptions").with(csrf()).with(signedInAs(accountRepository, "recepcao"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "001",
                                  "cpf": "111.111.111-11",
                                  "patientName": "Maria Silva",
                                  "age": 34,
                                  "sex": "F",
                                  "serviceTypeCode": "CG"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.callCode").value("001"));
    }

    @Test
    void shouldReturn400WhenRequestIsInvalid() throws Exception {
        mockMvc.perform(post("/api/v1/receptions").with(csrf()).with(signedInAs(accountRepository, "recepcao"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn404WhenVisitDoesNotExist() throws Exception {
        UUID id = UUID.randomUUID();
        given(findVisitUseCase.findById(id)).willThrow(new VisitNotFoundException(id));

        mockMvc.perform(get("/api/v1/receptions/" + id).with(signedInAs(accountRepository, "recepcao")))
                .andExpect(status().isNotFound());
    }
}
