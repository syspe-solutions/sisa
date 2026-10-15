package br.com.sisa.adapters.outbound.environment;

import java.util.Set;
import java.util.UUID;

import br.com.sisa.domain.environment.EnvironmentType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "environments")
@Getter
@NoArgsConstructor
@AllArgsConstructor
class EnvironmentJpaEntity {

    @Id
    private UUID id;

    private String name;

    @Enumerated(EnumType.STRING)
    private EnvironmentType type;

    private boolean active;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "environment_service_types", joinColumns = @JoinColumn(name = "environment_id"))
    @Column(name = "service_type_id")
    private Set<UUID> serviceTypeIds;
}
