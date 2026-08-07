package br.com.sisa.triagem.domain.port.in;

import br.com.sisa.triagem.domain.model.Triagem;

public interface CriarTriagemUseCase {

    Triagem criar(CriarTriagemCommand command);
}
