package br.com.sisa.adapters.outbound.document;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "medical_certificates")
@Getter
@NoArgsConstructor
@AllArgsConstructor
class MedicalCertificateJpaEntity {

    @Id
    private UUID id;

    private UUID patientId;
    private UUID visitId;
    private UUID issuedByUserId;
    private String issuedByName;
    private String issuedByLicenseNumber;
    private String reason;
    private String cidCode;
    private Integer restDays;
    private LocalDate restStartDate;
    private LocalDateTime issuedAt;
}
