package br.com.sisa.application.usecases.account;

import java.util.List;

import br.com.sisa.domain.account.Role;

public interface ListRolesUseCase {
    List<Role> list();
}
