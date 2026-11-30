package br.com.sisa.infrastructure.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.savedrequest.NullRequestCache;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

import br.com.sisa.adapters.inbound.controller.v1.ApiV1;
import br.com.sisa.application.ports.out.AccountRepository;
import br.com.sisa.domain.account.Role;

/**
 * Cookie-session authentication: sign-in creates a server-side session (stored in the database
 * by Spring Session) and the browser only holds an opaque HttpOnly cookie. Because browsers send
 * that cookie on their own, state-changing requests are CSRF-protected with the double-submit
 * {@code XSRF-TOKEN} cookie, which Angular echoes back in the {@code X-XSRF-TOKEN} header.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String API = ApiV1.PREFIX;
    private static final String[] STAFF = {
        Role.ADMIN_AUTHORITY, Role.RECEPTION_AUTHORITY, Role.NURSING_AUTHORITY, Role.MEDICINE_AUTHORITY
    };

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, AccountRepository accountRepository)
            throws Exception {
        // Loads the CSRF token eagerly so the XSRF-TOKEN cookie is set on the first response,
        // before the SPA's first POST (sign-in).
        CsrfTokenRequestAttributeHandler csrfHandler = new CsrfTokenRequestAttributeHandler();
        csrfHandler.setCsrfRequestAttributeName(null);

        CookieCsrfTokenRepository csrfRepository = CookieCsrfTokenRepository.withHttpOnlyFalse();
        csrfRepository.setCookieCustomizer(cookie -> cookie.sameSite("Lax"));

        http.csrf(csrf -> csrf.csrfTokenRepository(csrfRepository).csrfTokenRequestHandler(csrfHandler))
                .cors(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .securityContext(context -> context.securityContextRepository(securityContextRepository()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                // The default cache remembers the denied URL in the session, which would create a
                // database row for every anonymous request — and a SPA has no use for it.
                .requestCache(cache -> cache.requestCache(new NullRequestCache()))
                .exceptionHandling(errors -> errors.authenticationEntryPoint(
                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .addFilterAfter(new SessionRevalidationFilter(accountRepository), SecurityContextHolderFilter.class)
                .authorizeHttpRequests(auth -> auth
                        // An unhandled exception re-dispatches internally to /error; without this
                        // it would come back as a misleading 401 instead of the real 500.
                        .requestMatchers("/error")
                        .permitAll()
                        .requestMatchers(HttpMethod.POST, API + "/auth/login", API + "/auth/logout")
                        .permitAll()
                        // Public kiosk and waiting-room screens: the totem and the TV call panel.
                        .requestMatchers(HttpMethod.GET, API + "/service-types/**", API + "/calleds/panel",
                                API + "/clinic")
                        .permitAll()
                        .requestMatchers(HttpMethod.POST, API + "/tickets")
                        .permitAll()
                        // Operational screens, by sector. Authorities are the RBAC slugs.
                        .requestMatchers(HttpMethod.GET, API + "/receptions/**")
                        .hasAnyAuthority(STAFF)
                        .requestMatchers(API + "/receptions/**")
                        .hasAnyAuthority(Role.ADMIN_AUTHORITY, Role.RECEPTION_AUTHORITY)
                        .requestMatchers(HttpMethod.GET, API + "/triages/**")
                        .hasAnyAuthority(Role.ADMIN_AUTHORITY, Role.NURSING_AUTHORITY, Role.MEDICINE_AUTHORITY)
                        .requestMatchers(API + "/triages/**")
                        .hasAnyAuthority(Role.ADMIN_AUTHORITY, Role.NURSING_AUTHORITY)
                        .requestMatchers(API + "/calleds/**", API + "/visits/**")
                        .hasAnyAuthority(STAFF)
                        // Medical documents: only doctors and admins issue or reprint them.
                        .requestMatchers(API + "/prescriptions/**", API + "/medical-certificates/**",
                                API + "/attendance-declarations/**")
                        .hasAnyAuthority(Role.ADMIN_AUTHORITY, Role.MEDICINE_AUTHORITY)
                        // Management. Staff read the environments to pick where they call from.
                        .requestMatchers(HttpMethod.GET, API + "/environments/**")
                        .hasAnyAuthority(STAFF)
                        .requestMatchers(API + "/users/**", API + "/roles/**", API + "/service-types/**",
                                API + "/environments/**", API + "/clinic")
                        .hasAuthority(Role.ADMIN_AUTHORITY)
                        .requestMatchers(API + "/patients/**")
                        .hasAnyAuthority(STAFF)
                        .anyRequest()
                        .authenticated());

        return http.build();
    }

    @Bean
    SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    AuthenticationManager authenticationManager(AccountRepository accountRepository, PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(new LocalUserDetailsService(accountRepository));
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }

    @Bean
    LoginAttemptLimiter loginAttemptLimiter() {
        return new LoginAttemptLimiter();
    }
}
