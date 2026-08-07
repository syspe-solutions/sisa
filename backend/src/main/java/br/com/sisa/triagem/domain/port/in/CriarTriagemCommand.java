package br.com.sisa.triagem.domain.port.in;

import java.time.LocalDateTime;

import br.com.sisa.triagem.domain.model.Cor;

public record CriarTriagemCommand(
        String pacienteNome,
        String numeroAtendimento,
        Integer idade,
        String sexo,
        LocalDateTime chegadaEm,
        String queixaPrincipal,
        Cor classificacaoCor,
        String fluxograma,
        String profissionalNome,
        String profissionalCoren) {
}
