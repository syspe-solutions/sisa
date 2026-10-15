package br.com.sisa.adapters.outbound.clinic;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "clinics")
@Getter
@NoArgsConstructor
@AllArgsConstructor
class ClinicJpaEntity {

    @Id
    private UUID id;

    private String name;
    private String cnpj;
    private String cnes;
}
