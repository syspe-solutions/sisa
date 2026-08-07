package br.com.sisa.triagem.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;

@Getter
public class Triagem {

    private final UUID id;
    private final String pacienteNome;
    private final String numeroAtendimento;
    private final Integer idade;
    private final String sexo;
    private final LocalDateTime chegadaEm;
    private final String queixaPrincipal;
    private final Cor classificacaoCor;
    private final String fluxograma;
    private final String profissionalNome;
    private final String profissionalCoren;
    private final LocalDateTime classificadaEm;

    @Builder(access = AccessLevel.PRIVATE)
    private Triagem(UUID id, String pacienteNome, String numeroAtendimento, Integer idade, String sexo,
            LocalDateTime chegadaEm, String queixaPrincipal, Cor classificacaoCor, String fluxograma,
            String profissionalNome, String profissionalCoren, LocalDateTime classificadaEm) {
        this.id = id;
        this.pacienteNome = pacienteNome;
        this.numeroAtendimento = numeroAtendimento;
        this.idade = idade;
        this.sexo = sexo;
        this.chegadaEm = chegadaEm;
        this.queixaPrincipal = queixaPrincipal;
        this.classificacaoCor = classificacaoCor;
        this.fluxograma = fluxograma;
        this.profissionalNome = profissionalNome;
        this.profissionalCoren = profissionalCoren;
        this.classificadaEm = classificadaEm;
    }

    public static Triagem classificar(String pacienteNome, String numeroAtendimento, Integer idade, String sexo,
            LocalDateTime chegadaEm, String queixaPrincipal, Cor classificacaoCor, String fluxograma,
            String profissionalNome, String profissionalCoren) {
        return Triagem.builder()
                .id(UUID.randomUUID())
                .pacienteNome(pacienteNome)
                .numeroAtendimento(numeroAtendimento)
                .idade(idade)
                .sexo(sexo)
                .chegadaEm(chegadaEm)
                .queixaPrincipal(queixaPrincipal)
                .classificacaoCor(classificacaoCor)
                .fluxograma(fluxograma)
                .profissionalNome(profissionalNome)
                .profissionalCoren(profissionalCoren)
                .classificadaEm(LocalDateTime.now())
                .build();
    }

    public static Triagem restaurar(UUID id, String pacienteNome, String numeroAtendimento, Integer idade,
            String sexo, LocalDateTime chegadaEm, String queixaPrincipal, Cor classificacaoCor, String fluxograma,
            String profissionalNome, String profissionalCoren, LocalDateTime classificadaEm) {
        return Triagem.builder()
                .id(id)
                .pacienteNome(pacienteNome)
                .numeroAtendimento(numeroAtendimento)
                .idade(idade)
                .sexo(sexo)
                .chegadaEm(chegadaEm)
                .queixaPrincipal(queixaPrincipal)
                .classificacaoCor(classificacaoCor)
                .fluxograma(fluxograma)
                .profissionalNome(profissionalNome)
                .profissionalCoren(profissionalCoren)
                .classificadaEm(classificadaEm)
                .build();
    }
}
