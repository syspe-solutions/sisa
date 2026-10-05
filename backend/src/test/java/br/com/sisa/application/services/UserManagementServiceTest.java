package br.com.sisa.application.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.sisa.application.ports.out.RoleRepository;
import br.com.sisa.application.ports.out.UserAccountRepository;
import br.com.sisa.application.usecases.account.commands.UserCommand;
import br.com.sisa.domain.account.DuplicateUserException;
import br.com.sisa.domain.account.Role;
import br.com.sisa.domain.account.RoleNotFoundException;
import br.com.sisa.domain.account.SelfLockoutException;
import br.com.sisa.domain.account.UserAccount;
import br.com.sisa.domain.account.UserNotFoundException;

class UserManagementServiceTest {

    private final Role nursing = new Role(UUID.randomUUID(), "Enfermagem", List.of("enfermagem"));
    private final Role admin = new Role(UUID.randomUUID(), "Administrador", List.of("admin"));

    private final UserAccountRepository userRepository = mock(UserAccountRepository.class);
    private final RoleRepository roleRepository = mock(RoleRepository.class);
    private final UserManagementService service = new UserManagementService(userRepository, roleRepository);

    UserManagementServiceTest() {
        when(userRepository.save(any())).thenAnswer(call -> call.getArgument(0));
        when(roleRepository.findAllById(any())).thenAnswer(call -> {
            java.util.Collection<UUID> ids = call.getArgument(0);
            return List.of(nursing, admin).stream().filter(role -> ids.contains(role.id())).toList();
        });
    }

    private UserCommand command(String email, String cpf, UUID... roleIds) {
        return new UserCommand(" Camila Torres ", email, cpf, "COREN-SP 123", List.of(roleIds));
    }

    @Test
    void shouldPreRegisterAnActiveUserWithNormalizedEmailAndCpf() {
        when(userRepository.findByEmail("camila@clinica.com")).thenReturn(Optional.empty());

        UserAccount created = service.create(command(" Camila@Clinica.com ", "12345678901", nursing.id()));

        assertThat(created.email()).isEqualTo("camila@clinica.com");
        assertThat(created.name()).isEqualTo("Camila Torres");
        assertThat(created.cpf()).isEqualTo("123.456.789-01");
        assertThat(created.active()).isTrue();
        assertThat(created.roles()).containsExactly(nursing);
    }

    @Test
    void shouldRejectDuplicateEmail() {
        UserAccount existing = UserAccount.register("Camila", "camila@clinica.com", null, null, List.of());
        when(userRepository.findByEmail("camila@clinica.com")).thenReturn(Optional.of(existing));

        assertThrows(DuplicateUserException.class,
                () -> service.create(command("camila@clinica.com", null, nursing.id())));
    }

    @Test
    void shouldRejectDuplicateCpf() {
        UserAccount other = UserAccount.register("Outro", "outro@clinica.com", "123.456.789-01", null, List.of());
        when(userRepository.findByCpf("123.456.789-01")).thenReturn(Optional.of(other));

        assertThrows(DuplicateUserException.class,
                () -> service.create(command("camila@clinica.com", "12345678901", nursing.id())));
    }

    @Test
    void shouldRejectUnknownRole() {
        assertThrows(RoleNotFoundException.class,
                () -> service.create(command("camila@clinica.com", null, UUID.randomUUID())));
    }

    @Test
    void shouldAllowACreatedUserWithoutRolesOrCpf() {
        UserAccount created = service.create(new UserCommand("Camila", "camila@clinica.com", " ", null, null));

        assertThat(created.roles()).isEmpty();
        assertThat(created.cpf()).isNull();
    }

    @Test
    void shouldUpdateProfileAndRolesKeepingTheEmail() {
        UserAccount user = UserAccount.register("Camila", "camila@clinica.com", null, null, List.of(nursing));
        when(userRepository.findById(user.id())).thenReturn(Optional.of(user));

        UserAccount updated = service.update(UUID.randomUUID(), user.id(),
                command("ignored@x.com", null, admin.id()));

        assertThat(updated.email()).isEqualTo("camila@clinica.com");
        assertThat(updated.roles()).containsExactly(admin);
    }

    @Test
    void shouldNotLetAnAdminDropTheirOwnAdminRole() {
        UserAccount me = UserAccount.register("Eu", "eu@clinica.com", null, null, List.of(admin));
        when(userRepository.findById(me.id())).thenReturn(Optional.of(me));

        assertThrows(SelfLockoutException.class,
                () -> service.update(me.id(), me.id(), command("eu@clinica.com", null, nursing.id())));
    }

    @Test
    void shouldLetAnAdminKeepTheirOwnAdminRoleWhileEditing() {
        UserAccount me = UserAccount.register("Eu", "eu@clinica.com", null, null, List.of(admin));
        when(userRepository.findById(me.id())).thenReturn(Optional.of(me));

        UserAccount updated = service.update(me.id(), me.id(),
                command("eu@clinica.com", null, admin.id(), nursing.id()));

        assertThat(updated.roles()).containsExactlyInAnyOrder(admin, nursing);
    }

    @Test
    void shouldDeactivateAndReactivateAnotherUser() {
        UserAccount user = UserAccount.register("Camila", "camila@clinica.com", null, null, List.of());
        when(userRepository.findById(user.id())).thenReturn(Optional.of(user));

        assertThat(service.deactivate(UUID.randomUUID(), user.id()).active()).isFalse();
        assertThat(service.activate(user.id()).active()).isTrue();
    }

    @Test
    void shouldNotLetAnAdminDeactivateThemselves() {
        UUID me = UUID.randomUUID();

        assertThrows(SelfLockoutException.class, () -> service.deactivate(me, me));
    }

    @Test
    void shouldThrowWhenUserDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> service.findById(id));
    }
}
