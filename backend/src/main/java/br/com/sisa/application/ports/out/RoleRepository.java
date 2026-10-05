package br.com.sisa.application.ports.out;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import br.com.sisa.domain.account.Role;

public interface RoleRepository {

    List<Role> findAll();

    List<Role> findAllById(Collection<UUID> ids);
}
