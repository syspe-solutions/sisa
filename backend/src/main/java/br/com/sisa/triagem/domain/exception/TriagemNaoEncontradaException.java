package br.com.sisa.triagem.domain.exception;

import java.util.UUID;

import br.com.sisa.shared.exception.ResourceNotFoundException;

public class TriagemNaoEncontradaException extends ResourceNotFoundException {

    public TriagemNaoEncontradaException(UUID id) {
        super("Triagem não encontrada: " + id);
    }
}
