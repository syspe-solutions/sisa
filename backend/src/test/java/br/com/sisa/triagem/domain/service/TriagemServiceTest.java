package br.com.sisa.triagem.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.sisa.triagem.domain.exception.TriagemNaoEncontradaException;
import br.com.sisa.triagem.domain.model.Cor;
import br.com.sisa.triagem.domain.model.Triagem;
import br.com.sisa.triagem.domain.port.in.CriarTriagemCommand;
import br.com.sisa.triagem.domain.port.out.TriagemRepository;

class TriagemServiceTest {

    private final List<Triagem> triagensSalvas = new ArrayList<>();

    private final TriagemRepository repositorioEmMemoria = new TriagemRepository() {
        @Override
        public Triagem salvar(Triagem triagem) {
            triagensSalvas.add(triagem);
            return triagem;
        }

        @Override
        public Optional<Triagem> buscarPorId(UUID id) {
            return triagensSalvas.stream().filter(t -> t.getId().equals(id)).findFirst();
        }

        @Override
        public List<Triagem> listarTodas() {
            return List.copyOf(triagensSalvas);
        }
    };

    private final TriagemService triagemService = new TriagemService(repositorioEmMemoria);

    @Test
    void deveCriarERecuperarUmaTriagem() {
        CriarTriagemCommand comando = new CriarTriagemCommand(
                "Maria Silva", "2026-000123", 34, "F", LocalDateTime.now(),
                "Dor abdominal intensa", Cor.LARANJA, "Dor Abdominal", "Enf. João", "123456");

        Triagem criada = triagemService.criar(comando);

        assertThat(criada.getId()).isNotNull();
        assertThat(triagemService.buscarPorId(criada.getId()).getPacienteNome()).isEqualTo("Maria Silva");
        assertThat(triagemService.listar()).hasSize(1);
    }

    @Test
    void deveLancarExcecaoQuandoTriagemNaoExiste() {
        assertThrows(TriagemNaoEncontradaException.class,
                () -> triagemService.buscarPorId(UUID.randomUUID()));
    }
}
