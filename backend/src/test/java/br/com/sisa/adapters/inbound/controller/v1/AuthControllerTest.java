package br.com.sisa.adapters.inbound.controller.v1;

import static br.com.sisa.testsupport.Sessions.signedInAs;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import br.com.sisa.application.common.PageResult;
import br.com.sisa.application.ports.out.AccountRepository;
import br.com.sisa.application.usecases.account.ChangePasswordUseCase;
import br.com.sisa.application.usecases.patient.PatientManagementUseCase;
import br.com.sisa.domain.account.AccountCredentials;
import br.com.sisa.domain.account.AuthenticatedUser;
import br.com.sisa.domain.account.WrongPasswordException;
import br.com.sisa.infrastructure.security.SecurityConfig;

/** Sign-in, sign-out, session revalidation and the forced password change, against the real security chain. */
@WebMvcTest({AuthController.class, MeController.class, PatientController.class})
@Import(SecurityConfig.class)
class AuthControllerTest {

    private static final String PASSWORD = "senha-secreta-1";
    // Same strength as the application's encoder, so the real DaoAuthenticationProvider accepts it.
    private static final String HASH = new BCryptPasswordEncoder(12).encode(PASSWORD);

    @MockitoBean
    private AccountRepository accountRepository;

    @MockitoBean
    private ChangePasswordUseCase changePasswordUseCase;

    @MockitoBean
    private PatientManagementUseCase patientManagementUseCase;

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void stubPatients() {
        given(patientManagementUseCase.search(any(), any(), any())).willReturn(new PageResult<>(List.of(), 0, 20, 0));
    }

    private AuthenticatedUser user(String email, boolean active, boolean mustChange, String... authorities) {
        return AuthenticatedUser.of(UUID.randomUUID(), email, "Ana Souza", "COREN 1", active, mustChange,
                List.of(authorities));
    }

    /** Registers the account (the email makes each test independent of the shared attempt limiter). */
    private AuthenticatedUser register(String email, boolean active, boolean mustChange, String... authorities) {
        AuthenticatedUser user = user(email, active, mustChange, authorities);
        given(accountRepository.findCredentialsByEmail(email)).willReturn(Optional.of(new AccountCredentials(user, HASH)));
        given(accountRepository.findAuthenticatedById(user.getId())).willReturn(Optional.of(user));
        return user;
    }

    private String loginJson(String email, String password) {
        return "{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, password);
    }

    private MockHttpSession signIn(String email) throws Exception {
        MockHttpSession session = new MockHttpSession();
        mockMvc.perform(post("/api/v1/auth/login").with(csrf()).session(session)
                        .contentType(MediaType.APPLICATION_JSON).content(loginJson(email, PASSWORD)))
                .andExpect(status().isOk());
        return session;
    }

    @Test
    void shouldSignInAndReturnTheUserWithoutAnySecret() throws Exception {
        register("ana@clinica.com", true, false, "enfermagem");

        mockMvc.perform(post("/api/v1/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("ana@clinica.com", PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ana@clinica.com"))
                .andExpect(jsonPath("$.roles[0]").value("enfermagem"))
                .andExpect(jsonPath("$.mustChangePassword").value(false))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void shouldAcceptTheEmailInAnyCaseAndWithStraySpaces() throws Exception {
        register("caixa-alta@clinica.com", true, false, "recepcao");

        mockMvc.perform(post("/api/v1/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("  Caixa-Alta@Clinica.com ", PASSWORD)))
                .andExpect(status().isOk());
    }

    @Test
    void shouldKeepTheUserSignedInAcrossRequestsOfTheSameSession() throws Exception {
        register("sessao@clinica.com", true, false, "enfermagem");
        MockHttpSession session = signIn("sessao@clinica.com");

        mockMvc.perform(get("/api/v1/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("sessao@clinica.com"));
    }

    @Test
    void shouldAnswer401ToMeWhenNobodyIsSignedIn() throws Exception {
        mockMvc.perform(get("/api/v1/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRefuseSignInWithoutACsrfToken() throws Exception {
        register("csrf@clinica.com", true, false, "enfermagem");

        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("csrf@clinica.com", PASSWORD)))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRefuseAWrongPasswordWithAGenericMessage() throws Exception {
        register("errada@clinica.com", true, false, "enfermagem");

        mockMvc.perform(post("/api/v1/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("errada@clinica.com", "outra-senha-1")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("E-mail ou senha inválidos"));
    }

    @Test
    void shouldAnswerTheSameForAnUnknownEmail() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("ninguem@clinica.com", PASSWORD)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("E-mail ou senha inválidos"));
    }

    @Test
    void shouldRefuseAPreRegisteredAccountThatHasNoPasswordYet() throws Exception {
        AuthenticatedUser user = user("semsenha@clinica.com", true, true, "enfermagem");
        given(accountRepository.findCredentialsByEmail("semsenha@clinica.com"))
                .willReturn(Optional.of(new AccountCredentials(user, null)));

        mockMvc.perform(post("/api/v1/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("semsenha@clinica.com", PASSWORD)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRefuseADeactivatedAccountEvenWithTheRightPassword() throws Exception {
        register("inativa@clinica.com", false, false, "enfermagem");

        mockMvc.perform(post("/api/v1/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("inativa@clinica.com", PASSWORD)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("E-mail ou senha inválidos"));
    }

    @Test
    void shouldThrottleRepeatedWrongPasswords() throws Exception {
        register("forca-bruta@clinica.com", true, false, "enfermagem");

        for (int attempt = 1; attempt <= 5; attempt++) {
            mockMvc.perform(post("/api/v1/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson("forca-bruta@clinica.com", "errada-" + attempt)))
                    .andExpect(status().isUnauthorized());
        }
        // Even the right password is refused while blocked.
        mockMvc.perform(post("/api/v1/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("forca-bruta@clinica.com", PASSWORD)))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"));
    }

    @Test
    void shouldCutOffASessionWhoseAccountWasDeactivated() throws Exception {
        AuthenticatedUser user = register("desativada@clinica.com", true, false, "enfermagem");
        MockHttpSession session = signIn("desativada@clinica.com");
        mockMvc.perform(get("/api/v1/me").session(session)).andExpect(status().isOk());

        given(accountRepository.findAuthenticatedById(user.getId())).willReturn(Optional.of(
                AuthenticatedUser.of(user.getId(), user.getEmail(), user.getName(), null, false, false, List.of("enfermagem"))));

        mockMvc.perform(get("/api/v1/me").session(session)).andExpect(status().isUnauthorized());
    }

    @Test
    void shouldCutOffASessionWhoseAccountWasDeleted() throws Exception {
        AuthenticatedUser user = register("removida@clinica.com", true, false, "enfermagem");
        MockHttpSession session = signIn("removida@clinica.com");

        given(accountRepository.findAuthenticatedById(user.getId())).willReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/me").session(session)).andExpect(status().isUnauthorized());
    }

    @Test
    void shouldApplyRoleChangesToAnExistingSessionImmediately() throws Exception {
        AuthenticatedUser user = register("promovida@clinica.com", true, false, "recepcao");
        MockHttpSession session = signIn("promovida@clinica.com");
        mockMvc.perform(get("/api/v1/patients").session(session)).andExpect(status().isOk());

        // An admin takes the role away: the very next request is forbidden, no re-login needed.
        given(accountRepository.findAuthenticatedById(user.getId())).willReturn(Optional.of(
                AuthenticatedUser.of(user.getId(), user.getEmail(), user.getName(), null, true, false, List.of())));

        mockMvc.perform(get("/api/v1/patients").session(session)).andExpect(status().isForbidden());
    }

    @Test
    void shouldBlockEverythingExceptMeAndAuthWhileAPasswordChangeIsPending() throws Exception {
        AuthenticatedUser user = register("provisoria@clinica.com", true, true, "recepcao");
        MockHttpSession session = new MockHttpSession();
        mockMvc.perform(post("/api/v1/auth/login").with(csrf()).session(session)
                        .contentType(MediaType.APPLICATION_JSON).content(loginJson("provisoria@clinica.com", PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mustChangePassword").value(true));

        mockMvc.perform(get("/api/v1/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mustChangePassword").value(true));
        mockMvc.perform(get("/api/v1/patients").session(session))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("PASSWORD_CHANGE_REQUIRED"));

        mockMvc.perform(post("/api/v1/auth/change-password").with(csrf()).session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"" + PASSWORD + "\",\"newPassword\":\"nova-senha-2\"}"))
                .andExpect(status().isNoContent());
        verify(changePasswordUseCase).change(eq(user.getId()), eq(PASSWORD), eq("nova-senha-2"));

        // Once the flag is cleared in the database, the same session works normally again.
        given(accountRepository.findAuthenticatedById(user.getId())).willReturn(Optional.of(
                AuthenticatedUser.of(user.getId(), user.getEmail(), user.getName(), null, true, false, List.of("recepcao"))));
        mockMvc.perform(get("/api/v1/patients").session(session)).andExpect(status().isOk());
    }

    @Test
    void shouldMapAWrongCurrentPasswordToABadRequest() throws Exception {
        org.mockito.BDDMockito.willThrow(new WrongPasswordException("Senha atual incorreta"))
                .given(changePasswordUseCase).change(any(), any(), any());

        mockMvc.perform(post("/api/v1/auth/change-password").with(csrf()).with(signedInAs(accountRepository, "recepcao"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"errada\",\"newPassword\":\"nova-senha-2\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Senha atual incorreta"));
    }

    @Test
    void shouldRequireLoginToChangeAPassword() throws Exception {
        mockMvc.perform(post("/api/v1/auth/change-password").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"a\",\"newPassword\":\"b\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldSignOutAndDropTheSession() throws Exception {
        register("saida@clinica.com", true, false, "enfermagem");
        MockHttpSession session = signIn("saida@clinica.com");

        mockMvc.perform(post("/api/v1/auth/logout").with(csrf()).session(session)).andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/me").session(session)).andExpect(status().isUnauthorized());
    }
}
