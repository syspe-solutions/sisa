package br.com.sisa.adapters.outbound.account;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor
@AllArgsConstructor
class UserJpaEntity {
    
    @Id
    private UUID id;
    private String cpf;
    private String name;
    private String email;
    private String licenseNumber;
    private boolean active;
}
