package br.com.sisa.adapters.outbound.reception;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "service_types")
@Getter
@NoArgsConstructor
@AllArgsConstructor
class ServiceTypeJpaEntity {

    @Id
    private UUID id;

    private String code;
    private String name;
}
