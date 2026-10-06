package br.com.sisa.application.services;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import br.com.sisa.application.common.PageRequests;
import br.com.sisa.application.common.PageResult;
import br.com.sisa.application.ports.out.AccountRepository;
import br.com.sisa.application.ports.out.PasswordHasher;
import br.com.sisa.application.ports.out.RoleRepository;
import br.com.sisa.application.ports.out.UserAccountRepository;
import br.com.sisa.application.usecases.account.ListRolesUseCase;
import br.com.sisa.application.usecases.account.UserManagementUseCase;
import br.com.sisa.application.usecases.account.commands.UserCommand;
import br.com.sisa.domain.account.DuplicateUserException;
import br.com.sisa.domain.account.PasswordPolicy;
import br.com.sisa.domain.account.Role;
import br.com.sisa.domain.account.RoleNotFoundException;
import br.com.sisa.domain.account.SelfLockoutException;
import br.com.sisa.domain.account.UserAccount;
import br.com.sisa.domain.account.UserNotFoundException;
import br.com.sisa.domain.patient.Cpf;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserManagementService implements UserManagementUseCase, ListRolesUseCase {

    private final UserAccountRepository userAccountRepository;
    private final RoleRepository roleRepository;
    private final AccountRepository accountRepository;
    private final PasswordHasher passwordHasher;

    @Override
    public PageResult<UserAccount> search(String query, Boolean active, Integer page, Integer size) {
        return userAccountRepository.search(
                query == null ? "" : query.trim(), active, PageRequests.page(page), PageRequests.size(size));
    }

    @Override
    public UserAccount findById(UUID id) {
        return userAccountRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id.toString()));
    }

    @Override
    public UserAccount create(UserCommand command) {
        String email = command.email().trim().toLowerCase();
        if (userAccountRepository.findByEmail(email).isPresent()) {
            throw new DuplicateUserException("Já existe um usuário com o e-mail " + email);
        }
        String cpf = Cpf.normalizeOptional(command.cpf());
        assertCpfAvailable(cpf, null);
        PasswordPolicy.validate(command.temporaryPassword());

        return userAccountRepository.saveWithTemporaryPassword(
                UserAccount.register(command.name().trim(), email, cpf, blankToNull(command.licenseNumber()),
                        resolveRoles(command.roleIds())),
                passwordHasher.hash(command.temporaryPassword()));
    }

    @Override
    public UserAccount update(UUID actorId, UUID id, UserCommand command) {
        UserAccount user = findById(id);
        String cpf = Cpf.normalizeOptional(command.cpf());
        assertCpfAvailable(cpf, id);
        List<Role> roles = resolveRoles(command.roleIds());

        boolean dropsOwnAdmin = actorId.equals(id) && user.isAdmin() && roles.stream().noneMatch(Role::grantsAdmin);
        if (dropsOwnAdmin) {
            throw new SelfLockoutException("Você não pode remover o seu próprio papel de administrador");
        }

        return userAccountRepository.save(
                user.update(command.name().trim(), cpf, blankToNull(command.licenseNumber()), roles));
    }

    @Override
    public void resetPassword(UUID id, String temporaryPassword) {
        findById(id);
        PasswordPolicy.validate(temporaryPassword);
        accountRepository.updatePassword(id, passwordHasher.hash(temporaryPassword), true);
    }

    @Override
    public UserAccount activate(UUID id) {
        return userAccountRepository.save(findById(id).withActive(true));
    }

    @Override
    public UserAccount deactivate(UUID actorId, UUID id) {
        if (actorId.equals(id)) {
            throw new SelfLockoutException("Você não pode desativar a sua própria conta");
        }
        return userAccountRepository.save(findById(id).withActive(false));
    }

    @Override
    public List<Role> list() {
        return roleRepository.findAll();
    }

    private void assertCpfAvailable(String cpf, UUID userId) {
        if (cpf == null) {
            return;
        }
        userAccountRepository.findByCpf(cpf)
                .filter(other -> !other.id().equals(userId))
                .ifPresent(other -> {
                    throw new DuplicateUserException("Já existe um usuário com o CPF " + cpf);
                });
    }

    private List<Role> resolveRoles(Collection<UUID> roleIds) {
        List<UUID> ids = roleIds == null ? List.of() : List.copyOf(new LinkedHashSet<>(roleIds));
        List<Role> roles = roleRepository.findAllById(ids);
        for (UUID id : ids) {
            if (roles.stream().noneMatch(role -> role.id().equals(id))) {
                throw new RoleNotFoundException(id.toString());
            }
        }
        return roles;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
