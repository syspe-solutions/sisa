package br.com.sisa.triagem.domain.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import br.com.sisa.triagem.domain.exception.TriagemNaoEncontradaException;
import br.com.sisa.triagem.domain.model.Triagem;
import br.com.sisa.triagem.domain.port.in.BuscarTriagemUseCase;
import br.com.sisa.triagem.domain.port.in.CriarTriagemCommand;
import br.com.sisa.triagem.domain.port.in.CriarTriagemUseCase;
import br.com.sisa.triagem.domain.port.in.ListarTriagensUseCase;
import br.com.sisa.triagem.domain.port.out.TriagemRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TriagemService implements CriarTriagemUseCase, BuscarTriagemUseCase, ListarTriagensUseCase {

    private final TriagemRepository triagemRepository;

    @Override
    public Triagem criar(CriarTriagemCommand command) {
        Triagem triagem = Triagem.classificar(
                command.pacienteNome(),
                command.numeroAtendimento(),
                command.idade(),
                command.sexo(),
                command.chegadaEm(),
                command.queixaPrincipal(),
                command.classificacaoCor(),
                command.fluxograma(),
                command.profissionalNome(),
                command.profissionalCoren());
        return triagemRepository.salvar(triagem);
    }

    @Override
    public Triagem buscarPorId(UUID id) {
        return triagemRepository.buscarPorId(id)
                .orElseThrow(() -> new TriagemNaoEncontradaException(id));
    }

    @Override
    public List<Triagem> listar() {
        return triagemRepository.listarTodas();
    }
}
