package br.com.sisa.triagem.adapter.in.web.v1.dto;

import java.time.LocalDateTime;

import br.com.sisa.triagem.domain.model.Cor;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CriarTriagemRequest(
        @NotBlank String pacienteNome,
        @NotBlank String numeroAtendimento,
        @Positive Integer idade,
        @NotBlank String sexo,
        @NotNull LocalDateTime chegadaEm,
        @NotBlank String queixaPrincipal,
        @NotNull Cor classificacaoCor,
        @NotBlank String fluxograma,
        @NotBlank String profissionalNome,
        @NotBlank String profissionalCoren) {
}
