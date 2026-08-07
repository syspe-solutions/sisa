package br.com.sisa.triagem.adapter.out.persistence;

import java.time.LocalDateTime;
import java.util.UUID;

import br.com.sisa.triagem.domain.model.Cor;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "triagens")
@Getter
@NoArgsConstructor
@AllArgsConstructor
class TriagemJpaEntity {

    @Id
    private UUID id;

    private String pacienteNome;
    private String numeroAtendimento;
    private Integer idade;
    private String sexo;
    private LocalDateTime chegadaEm;
    private String queixaPrincipal;

    @Enumerated(EnumType.STRING)
    private Cor classificacaoCor;

    private String fluxograma;
    private String profissionalNome;
    private String profissionalCoren;
    private LocalDateTime classificadaEm;
}
