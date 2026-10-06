package br.com.sisa.infrastructure.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import br.com.sisa.adapters.inbound.controller.v1.ApiV1;
import br.com.sisa.application.ports.out.AccountRepository;
import br.com.sisa.domain.account.AuthenticatedUser;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

/**
 * Re-reads the signed-in user on every request, so what the session remembers can never
 * outlive the truth: a deactivated or deleted account is signed out immediately, role changes
 * apply at once, and a pending password change blocks everything except changing it.
 *
 * <p>The refreshed authentication only lives for the request; it is not written back to the session.
 */
@RequiredArgsConstructor
class SessionRevalidationFilter extends OncePerRequestFilter {

    /** Machine-readable error the frontend uses to send the user to the change-password screen. */
    static final String PASSWORD_CHANGE_REQUIRED = "PASSWORD_CHANGE_REQUIRED";

    private static final String ME_PATH = ApiV1.PREFIX + "/me";
    private static final String AUTH_PREFIX = ApiV1.PREFIX + "/auth/";

    private final AccountRepository accountRepository;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication current = SecurityContextHolder.getContext().getAuthentication();

        if (current != null && current.getPrincipal() instanceof SessionUser sessionUser) {
            AuthenticatedUser fresh = accountRepository
                    .findAuthenticatedById(sessionUser.getUser().getId())
                    .filter(AuthenticatedUser::isActive)
                    .orElse(null);

            if (fresh == null) {
                signOut(request);
            } else {
                SessionUser refreshed = new SessionUser(fresh, null);
                SecurityContext context = SecurityContextHolder.createEmptyContext();
                context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                        refreshed, null, refreshed.getAuthorities()));
                SecurityContextHolder.setContext(context);

                if (fresh.isMustChangePassword() && !allowedWhilePasswordChangePending(request)) {
                    rejectPendingPasswordChange(response);
                    return;
                }
            }
        }
        chain.doFilter(request, response);
    }

    private static boolean allowedWhilePasswordChangePending(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.equals(ME_PATH) || path.startsWith(AUTH_PREFIX);
    }

    private static void signOut(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
    }

    private static void rejectPendingPasswordChange(HttpServletResponse response) throws IOException {
        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write("{\"status\":403,\"error\":\"" + PASSWORD_CHANGE_REQUIRED
                + "\",\"message\":\"Troque a senha provisória para continuar\",\"details\":[]}");
    }
}
