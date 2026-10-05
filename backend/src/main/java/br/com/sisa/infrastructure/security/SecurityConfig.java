package br.com.sisa.infrastructure.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfigurationSource;

import br.com.sisa.adapters.inbound.controller.v1.ApiV1;
import br.com.sisa.domain.account.Role;
import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final Auth0JwtAuthenticationConverter auth0JwtAuthenticationConverter;
    private final CorsConfigurationSource corsConfigurationSource;

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(CsrfConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**")
                        .permitAll()
                        // An unhandled exception from a permitAll endpoint re-dispatches
                        // internally to /error; without this it falls through to
                        // anyRequest().authenticated() and comes back as a misleading 401
                        // instead of the real 500.
                        .requestMatchers("/error")
                        .permitAll()
                        // Operational screens (reception, triage, caller, totem) are not gated yet:
                        // locking them down needs the frontend to attach a token to every call and a
                        // route guard. Follow-up. The service-type listing stays public for the totem.
                        .requestMatchers(HttpMethod.GET, ApiV1.PREFIX + "/service-types/**")
                        .permitAll()
                        .requestMatchers(
                                ApiV1.PREFIX + "/receptions/**", ApiV1.PREFIX + "/triages/**",
                                ApiV1.PREFIX + "/calleds/**", ApiV1.PREFIX + "/tickets/**")
                        .permitAll()
                        // Management endpoints: authority names are the sector/hierarchy slugs
                        // from the RBAC catalog (see AccountPersistenceMapper).
                        .requestMatchers(ApiV1.PREFIX + "/users/**", ApiV1.PREFIX + "/roles/**",
                                ApiV1.PREFIX + "/service-types/**")
                        .hasAuthority(Role.ADMIN_AUTHORITY)
                        .requestMatchers(ApiV1.PREFIX + "/patients/**")
                        .hasAnyAuthority(Role.ADMIN_AUTHORITY, "recepcao", "enfermagem", "medicina")
                        .anyRequest()
                        .authenticated())
                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(auth0JwtAuthenticationConverter)));

        return http.build();
    }
}
