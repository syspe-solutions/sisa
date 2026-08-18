package br.com.sisa.adapters.outbound.account;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "roles")
@Getter
@NoArgsConstructor
@AllArgsConstructor
class RoleJpaEntity {

    @Id
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "sector_id")
    private SectorJpaEntity sector;

    @ManyToOne
    @JoinColumn(name = "hierarchy_id")
    private HierarchyJpaEntity hierarchy;
}
