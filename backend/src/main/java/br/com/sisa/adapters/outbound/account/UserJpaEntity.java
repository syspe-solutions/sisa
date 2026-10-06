package br.com.sisa.adapters.outbound.account;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
class UserJpaEntity {

    @Setter(lombok.AccessLevel.NONE)
    @Id
    private UUID id;

    private String cpf;
    private String name;
    private String email;
    private String licenseNumber;
    private boolean active;
    private String passwordHash;
    private boolean mustChangePassword;

    /** For brand-new rows only: the id of a persisted row never changes. */
    void setIdOnce(UUID newId) {
        if (this.id != null) {
            throw new IllegalStateException("id already assigned");
        }
        this.id = newId;
    }
}
