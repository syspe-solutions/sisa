package br.com.sisa.adapters.outbound.patient;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "patients")
@Getter
@NoArgsConstructor
@AllArgsConstructor
class PatientJpaEntity {
    
    @Id
    private UUID id;

    private String cpf;
    private String patientName;
    private Integer age;
    private String sex;

    

}
