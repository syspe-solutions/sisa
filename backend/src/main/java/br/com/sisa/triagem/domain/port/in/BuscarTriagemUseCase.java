package br.com.sisa.triagem.domain.port.in;

import java.util.UUID;

import br.com.sisa.triagem.domain.model.Triagem;

public interface BuscarTriagemUseCase {

    Triagem buscarPorId(UUID id);
}
