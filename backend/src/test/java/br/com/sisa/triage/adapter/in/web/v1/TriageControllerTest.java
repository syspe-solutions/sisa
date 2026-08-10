package br.com.sisa.triage.adapter.in.web.v1;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import br.com.sisa.triage.domain.exception.TriageNotFoundException;
import br.com.sisa.triage.domain.model.Triage;
import br.com.sisa.triage.domain.model.TriageColor;
import br.com.sisa.triage.domain.port.in.CreateTriageUseCase;
import br.com.sisa.triage.domain.port.in.FindTriageUseCase;
import br.com.sisa.triage.domain.port.in.ListTriagesUseCase;

@WebMvcTest(TriageController.class)
class TriageControllerTest {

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
        Triage triage = Triage.classify("Maria Silva", "2026-000123", 34, "F", LocalDateTime.now(),
                "Severe abdominal pain", TriageColor.ORANGE, "Abdominal Pain", "Nurse John", "123456");
        given(createTriageUseCase.create(any())).willReturn(triage);

        mockMvc.perform(post("/api/v1/triages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "patientName": "Maria Silva",
                                  "visitNumber": "2026-000123",
                                  "age": 34,
                                  "sex": "F",
                                  "arrivedAt": "2026-08-07T10:00:00",
                                  "chiefComplaint": "Severe abdominal pain",
                                  "triageColor": "ORANGE",
                                  "flowchart": "Abdominal Pain",
                                  "professionalName": "Nurse John",
                                  "professionalLicenseNumber": "123456"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.patientName").value("Maria Silva"))
                .andExpect(jsonPath("$.triageColor").value("ORANGE"));
    }

    @Test
    void shouldReturn400WhenRequestIsInvalid() throws Exception {
        mockMvc.perform(post("/api/v1/triages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn404WhenTriageDoesNotExist() throws Exception {
        UUID id = UUID.randomUUID();
        given(findTriageUseCase.findById(id)).willThrow(new TriageNotFoundException(id));

        mockMvc.perform(get("/api/v1/triages/" + id))
                .andExpect(status().isNotFound());
    }
}
