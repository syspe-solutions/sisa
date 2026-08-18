package br.com.sisa.adapters.outbound.account;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "sectors")
@Getter
@NoArgsConstructor
@AllArgsConstructor
class SectorJpaEntity {
    
    @Id
    private UUID id;
    private String name;
    private String slug;
}
