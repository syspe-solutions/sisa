package br.com.sisa.adapters.outbound.account;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;


@Embeddable
@Getter
@NoArgsConstructor
@AllArgsConstructor
class UserRoleId implements Serializable {
    private UUID userId;
    private UUID roleId;

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof UserRoleId that)) return false;
        return Objects.equals(userId, that.userId) && Objects.equals(roleId, that.roleId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, roleId);
    }
}


@Entity
@Table(name = "users_roles")
@Getter
@NoArgsConstructor
@AllArgsConstructor
class UserRoleJpaEntity {
    @EmbeddedId
    private UserRoleId id;

    @ManyToOne
    @MapsId("roleId")
    @JoinColumn(name = "role_id")
    private RoleJpaEntity role;

    @ManyToOne
    @MapsId("userId")
    @JoinColumn(name = "user_id")
    private UserJpaEntity user;
}
