package br.com.sisa.adapters.outbound.reception;

import java.time.LocalDateTime;
import java.util.UUID;

import br.com.sisa.domain.environment.EnvironmentType;
import br.com.sisa.domain.reception.MovementType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "visit_movements")
@Getter
@NoArgsConstructor
@AllArgsConstructor
class VisitMovementJpaEntity {

    @Id
    private UUID id;

    private UUID visitId;

    @Enumerated(EnumType.STRING)
    private MovementType type;

    private LocalDateTime occurredAt;
    private UUID environmentId;

    @Enumerated(EnumType.STRING)
    private EnvironmentType destinationType;
}
