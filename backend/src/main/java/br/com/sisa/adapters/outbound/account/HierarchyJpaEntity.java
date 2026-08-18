package br.com.sisa.adapters.outbound.account;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "hierarchies")
@Getter
@NoArgsConstructor
@AllArgsConstructor
class HierarchyJpaEntity {
    @Id
    private UUID id;
    private String name;
    private String slug;
}
