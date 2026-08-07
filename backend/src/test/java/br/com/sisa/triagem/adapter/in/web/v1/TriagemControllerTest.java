package br.com.sisa.triagem.adapter.in.web.v1;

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

import br.com.sisa.triagem.domain.exception.TriagemNaoEncontradaException;
import br.com.sisa.triagem.domain.model.Cor;
import br.com.sisa.triagem.domain.model.Triagem;
import br.com.sisa.triagem.domain.port.in.BuscarTriagemUseCase;
import br.com.sisa.triagem.domain.port.in.CriarTriagemUseCase;
import br.com.sisa.triagem.domain.port.in.ListarTriagensUseCase;

@WebMvcTest(TriagemController.class)
class TriagemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CriarTriagemUseCase criarTriagemUseCase;

    @MockitoBean
    private BuscarTriagemUseCase buscarTriagemUseCase;

    @MockitoBean
    private ListarTriagensUseCase listarTriagensUseCase;

    @Test
    void deveCriarTriagemERetornar201() throws Exception {
        Triagem triagem = Triagem.classificar("Maria Silva", "2026-000123", 34, "F", LocalDateTime.now(),
                "Dor abdominal intensa", Cor.LARANJA, "Dor Abdominal", "Enf. João", "123456");
        given(criarTriagemUseCase.criar(any())).willReturn(triagem);

        mockMvc.perform(post("/api/v1/triagens")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "pacienteNome": "Maria Silva",
                                  "numeroAtendimento": "2026-000123",
                                  "idade": 34,
                                  "sexo": "F",
                                  "chegadaEm": "2026-08-07T10:00:00",
                                  "queixaPrincipal": "Dor abdominal intensa",
                                  "classificacaoCor": "LARANJA",
                                  "fluxograma": "Dor Abdominal",
                                  "profissionalNome": "Enf. João",
                                  "profissionalCoren": "123456"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.pacienteNome").value("Maria Silva"))
                .andExpect(jsonPath("$.classificacaoCor").value("LARANJA"));
    }

    @Test
    void deveRetornar400QuandoRequisicaoInvalida() throws Exception {
        mockMvc.perform(post("/api/v1/triagens")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRetornar404QuandoTriagemNaoExiste() throws Exception {
        UUID id = UUID.randomUUID();
        given(buscarTriagemUseCase.buscarPorId(id)).willThrow(new TriagemNaoEncontradaException(id));

        mockMvc.perform(get("/api/v1/triagens/" + id))
                .andExpect(status().isNotFound());
    }
}
