package br.com.sisa.adapters.outbound.reception;

import java.time.LocalDateTime;
import java.util.UUID;

import br.com.sisa.domain.environment.EnvironmentType;
import br.com.sisa.domain.reception.VisitStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "visits")
@Getter
@NoArgsConstructor
@AllArgsConstructor
class VisitJpaEntity {

    @Id
    private UUID id;

    private UUID patientId;
    private UUID serviceTypeId;
    private String callCode;
    private LocalDateTime arrivedAt;

    @Enumerated(EnumType.STRING)
    private VisitStatus status;

    private LocalDateTime calledAt;
    private UUID calledEnvironmentId;

    @Enumerated(EnumType.STRING)
    private EnvironmentType destinationType;

    private LocalDateTime finishedAt;
}
