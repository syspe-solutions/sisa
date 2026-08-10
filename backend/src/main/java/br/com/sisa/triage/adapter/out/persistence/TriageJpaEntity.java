package br.com.sisa.triage.adapter.out.persistence;

import java.time.LocalDateTime;
import java.util.UUID;

import br.com.sisa.triage.domain.model.TriageColor;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "triages")
@Getter
@NoArgsConstructor
@AllArgsConstructor
class TriageJpaEntity {

    @Id
    private UUID id;

    private String patientName;
    private String visitNumber;
    private Integer age;
    private String sex;
    private LocalDateTime arrivedAt;
    private String chiefComplaint;

    @Enumerated(EnumType.STRING)
    private TriageColor triageColor;

    private String flowchart;
    private String professionalName;
    private String professionalLicenseNumber;
    private LocalDateTime classifiedAt;
}
