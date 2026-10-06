package br.com.sisa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import br.com.sisa.application.ports.out.PasswordHasher;
import br.com.sisa.application.ports.out.RoleRepository;
import br.com.sisa.application.ports.out.UserAccountRepository;
import br.com.sisa.application.usecases.account.BootstrapAdminUseCase;
import br.com.sisa.domain.account.Role;
import br.com.sisa.domain.account.UserAccount;
import jakarta.servlet.http.Cookie;

/**
 * The whole sign-in story against the real stack: Spring Security, CSRF double-submit, Spring
 * Session on a throwaway PostgreSQL, Flyway migrations and the bootstrap administrator.
 */
@SpringBootTest(properties = {
        "sisa.security.bootstrap-admin.email=Chefe@Clinica.com",
        "sisa.security.bootstrap-admin.name=Chefe",
        "sisa.security.bootstrap-admin.password=provisoria-chefe"
})
@AutoConfigureMockMvc
@Testcontainers
class AuthenticationFlowTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private UserAccountRepository users;

    @Autowired
    private RoleRepository roles;

    @Autowired
    private PasswordHasher passwordHasher;

    @Autowired
    private BootstrapAdminUseCase bootstrapAdmin;

    /** The database is shared by the tests of this class: start with no sessions and put the bootstrap admin back as the app created it. */
    @BeforeEach
    void restoreBootstrapAdmin() {
        jdbc.update("delete from spring_session");
        jdbc.update("update users set password_hash = ?, must_change_password = true where email = 'chefe@clinica.com'",
                passwordHasher.hash("provisoria-chefe"));
    }

    /** What the browser does: GET something first so the server hands out the XSRF-TOKEN cookie. */
    private Cookie xsrfCookie() throws Exception {
        MockHttpServletResponse response = mockMvc.perform(get("/api/v1/service-types")).andReturn().getResponse();
        Cookie cookie = response.getCookie("XSRF-TOKEN");
        assertThat(cookie).as("the server sets the XSRF-TOKEN cookie on the first response").isNotNull();
        assertThat(cookie.isHttpOnly()).as("Angular must be able to read it").isFalse();
        return cookie;
    }

    private MockHttpServletRequestBuilder withCsrf(MockHttpServletRequestBuilder request, Cookie xsrf) {
        return request.cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue());
    }

    private record SignedIn(Cookie session, Cookie xsrf, MockHttpServletResponse response) {
    }

    private SignedIn signIn(String email, String password) throws Exception {
        Cookie xsrf = xsrfCookie();
        MockHttpServletResponse response = mockMvc.perform(withCsrf(post("/api/v1/auth/login"), xsrf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, password)))
                .andExpect(status().isOk())
                .andReturn().getResponse();
        Cookie session = response.getCookie("SISA_SESSION");
        assertThat(session).as("a session cookie is issued on sign-in; Set-Cookie=" + response.getHeaders(HttpHeaders.SET_COOKIE)).isNotNull();
        return new SignedIn(session, xsrf, response);
    }

    private MockHttpServletRequestBuilder as(MockHttpServletRequestBuilder request, SignedIn signedIn) {
        return request.cookie(signedIn.session(), signedIn.xsrf()).header("X-XSRF-TOKEN", signedIn.xsrf().getValue());
    }

    @Test
    void shouldIssueAnHttpOnlySessionCookieAndKeepTheSessionInTheDatabase() throws Exception {
        SignedIn signedIn = signIn("chefe@clinica.com", "provisoria-chefe");

        String setCookie = signedIn.response().getHeaders(HttpHeaders.SET_COOKIE).stream()
                .filter(header -> header.startsWith("SISA_SESSION="))
                .findFirst().orElseThrow();
        assertThat(setCookie).contains("HttpOnly").contains("SameSite=Lax").contains("Path=/");

        Integer rows = jdbc.queryForObject(
                "select count(*) from spring_session where principal_name = ?", Integer.class, "chefe@clinica.com");
        assertThat(rows).isEqualTo(1);
    }

    @Test
    void shouldForceTheBootstrapAdminToReplaceTheTemporaryPasswordBeforeAnythingElse() throws Exception {
        SignedIn signedIn = signIn("chefe@clinica.com", "provisoria-chefe");

        mockMvc.perform(as(get("/api/v1/me"), signedIn))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mustChangePassword").value(true))
                .andExpect(jsonPath("$.roles[0]").value("admin"));
        mockMvc.perform(as(get("/api/v1/users"), signedIn))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("PASSWORD_CHANGE_REQUIRED"));

        mockMvc.perform(as(post("/api/v1/auth/change-password"), signedIn).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"provisoria-chefe\",\"newPassword\":\"senha-definitiva-1\"}"))
                .andExpect(status().isNoContent());

        // Same session, no new sign-in needed: the API is open now.
        mockMvc.perform(as(get("/api/v1/users"), signedIn)).andExpect(status().isOk());

        // The old password no longer works, the new one does.
        Cookie xsrf = xsrfCookie();
        mockMvc.perform(withCsrf(post("/api/v1/auth/login"), xsrf).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"chefe@clinica.com\",\"password\":\"provisoria-chefe\"}"))
                .andExpect(status().isUnauthorized());
        signIn("chefe@clinica.com", "senha-definitiva-1");
    }

    @Test
    void shouldNotOverwriteAChosenPasswordWhenTheBootstrapRunsAgain() throws Exception {
        SignedIn first = signIn("chefe@clinica.com", "provisoria-chefe");
        mockMvc.perform(as(post("/api/v1/auth/change-password"), first).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"provisoria-chefe\",\"newPassword\":\"escolhida-pelo-chefe\"}"))
                .andExpect(status().isNoContent());

        bootstrapAdmin.ensureAdmin("chefe@clinica.com", "Chefe", "provisoria-chefe");

        signIn("chefe@clinica.com", "escolhida-pelo-chefe");
    }

    @Test
    void shouldRejectAStateChangingRequestWhoseCsrfHeaderDoesNotMatchTheCookie() throws Exception {
        Cookie xsrf = xsrfCookie();

        mockMvc.perform(post("/api/v1/auth/login").cookie(xsrf).header("X-XSRF-TOKEN", "forged-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"chefe@clinica.com\",\"password\":\"provisoria-chefe\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/auth/login").cookie(xsrf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"chefe@clinica.com\",\"password\":\"provisoria-chefe\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldNotCreateASessionForAnonymousRequests() throws Exception {
        mockMvc.perform(get("/api/v1/me")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/patients")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/service-types")).andExpect(status().isOk());
        Cookie xsrf = xsrfCookie();
        mockMvc.perform(withCsrf(post("/api/v1/auth/login"), xsrf).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ninguem@clinica.com\",\"password\":\"qualquer-coisa\"}"))
                .andExpect(status().isUnauthorized());

        assertThat(jdbc.queryForObject("select count(*) from spring_session", Integer.class)).isZero();
    }

    @Test
    void shouldDropTheSessionFromTheDatabaseOnSignOut() throws Exception {
        UserAccount ana = users.saveWithTemporaryPassword(
                UserAccount.register("Ana Souza", "ana.saida@clinica.com", null, null, List.of(role("enfermagem"))),
                passwordHasher.hash("senha-da-ana-1"));
        users.save(ana);
        // A temporary password forces a change; clear it so the flow below is the normal one.
        jdbc.update("update users set must_change_password = false where id = ?", ana.id());

        SignedIn signedIn = signIn("ana.saida@clinica.com", "senha-da-ana-1");
        assertThat(sessionRows("ana.saida@clinica.com")).isEqualTo(1);

        mockMvc.perform(as(post("/api/v1/auth/logout"), signedIn)).andExpect(status().isNoContent());

        assertThat(sessionRows("ana.saida@clinica.com")).isZero();
        mockMvc.perform(as(get("/api/v1/me"), signedIn)).andExpect(status().isUnauthorized());
    }

    @Test
    void shouldCutOffAnActiveSessionTheMomentTheAccountIsDeactivated() throws Exception {
        UserAccount bruno = users.saveWithTemporaryPassword(
                UserAccount.register("Bruno Lima", "bruno.inativo@clinica.com", null, null, List.of(role("recepcao"))),
                passwordHasher.hash("senha-do-bruno-1"));
        jdbc.update("update users set must_change_password = false where id = ?", bruno.id());

        SignedIn signedIn = signIn("bruno.inativo@clinica.com", "senha-do-bruno-1");
        mockMvc.perform(as(get("/api/v1/patients"), signedIn)).andExpect(status().isOk());

        users.save(bruno.withActive(false));

        mockMvc.perform(as(get("/api/v1/patients"), signedIn)).andExpect(status().isUnauthorized());
        Cookie xsrf = xsrfCookie();
        mockMvc.perform(withCsrf(post("/api/v1/auth/login"), xsrf).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"bruno.inativo@clinica.com\",\"password\":\"senha-do-bruno-1\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldNotLetAUserWithoutTheRoleReachManagementEndpoints() throws Exception {
        UserAccount carla = users.saveWithTemporaryPassword(
                UserAccount.register("Carla Reis", "carla.sem.admin@clinica.com", null, null, List.of(role("recepcao"))),
                passwordHasher.hash("senha-da-carla-1"));
        jdbc.update("update users set must_change_password = false where id = ?", carla.id());
        SignedIn signedIn = signIn("carla.sem.admin@clinica.com", "senha-da-carla-1");

        mockMvc.perform(as(get("/api/v1/users"), signedIn)).andExpect(status().isForbidden());
        mockMvc.perform(as(get("/api/v1/triages"), signedIn)).andExpect(status().isForbidden());
        mockMvc.perform(as(get("/api/v1/patients"), signedIn)).andExpect(status().isOk());
    }

    private Role role(String authority) {
        return roles.findAll().stream()
                .filter(role -> role.authorities().contains(authority))
                .findFirst().orElseThrow();
    }

    private Integer sessionRows(String principal) {
        return jdbc.queryForObject("select count(*) from spring_session where principal_name = ?", Integer.class, principal);
    }
}
