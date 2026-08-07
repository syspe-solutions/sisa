package br.com.sisa.triagem.domain.port.in;

import java.util.List;

import br.com.sisa.triagem.domain.model.Triagem;

public interface ListarTriagensUseCase {

    List<Triagem> listar();
}
