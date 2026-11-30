package br.com.sisa.adapters.outbound.document;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import br.com.sisa.domain.document.Medication;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "prescriptions")
@Getter
@NoArgsConstructor
@AllArgsConstructor
class PrescriptionJpaEntity {

    @Id
    private UUID id;

    private UUID patientId;
    private UUID visitId;
    private UUID issuedByUserId;
    private String issuedByName;
    private String issuedByLicenseNumber;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<Medication> medications;

    private String instructions;
    private LocalDateTime issuedAt;
}
