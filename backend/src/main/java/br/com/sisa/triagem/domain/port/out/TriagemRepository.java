package br.com.sisa.triagem.domain.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.sisa.triagem.domain.model.Triagem;

public interface TriagemRepository {

    Triagem salvar(Triagem triagem);

    Optional<Triagem> buscarPorId(UUID id);

    List<Triagem> listarTodas();
}
