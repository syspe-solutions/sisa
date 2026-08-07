package br.com.sisa.triagem.adapter.in.web.v1.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import br.com.sisa.triagem.domain.model.Cor;

public record TriagemResponse(
        UUID id,
        String pacienteNome,
        String numeroAtendimento,
        Integer idade,
        String sexo,
        LocalDateTime chegadaEm,
        String queixaPrincipal,
        Cor classificacaoCor,
        String fluxograma,
        String profissionalNome,
        String profissionalCoren,
        LocalDateTime classificadaEm) {
}
