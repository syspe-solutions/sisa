package br.com.sisa.adapters.inbound.controller.v1;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.sisa.adapters.inbound.dto.v1.ChangePasswordRequest;
import br.com.sisa.adapters.inbound.dto.v1.LoginRequest;
import br.com.sisa.adapters.inbound.mappers.v1.UserWebMapper;
import br.com.sisa.application.usecases.account.ChangePasswordUseCase;
import br.com.sisa.domain.account.AuthenticatedUser;
import br.com.sisa.infrastructure.config.exceptions.ApiErrorResponse;
import br.com.sisa.infrastructure.security.LoginAttemptLimiter;
import br.com.sisa.infrastructure.security.SessionUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/** Sign-in, sign-out and password change. The session itself travels in an HttpOnly cookie. */
@RestController
@RequestMapping(ApiV1.PREFIX + "/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final LoginAttemptLimiter loginAttemptLimiter;
    private final ChangePasswordUseCase changePasswordUseCase;

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequest body, HttpServletRequest request, HttpServletResponse response) {
        String email = body.email().trim().toLowerCase();
        String attemptKey = email + "|" + request.getRemoteAddr();

        if (loginAttemptLimiter.isBlocked(attemptKey)) {
            long retryAfterSeconds = Math.max(1, loginAttemptLimiter.retryAfter(attemptKey).toSeconds());
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .header(HttpHeaders.RETRY_AFTER, String.valueOf(retryAfterSeconds))
                    .body(ApiErrorResponse.of(HttpStatus.TOO_MANY_REQUESTS.value(), "Too many attempts",
                            "Muitas tentativas. Tente novamente em alguns minutos."));
        }

        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(email, body.password()));
        } catch (AuthenticationException failure) {
            // Unknown email, wrong password, no password set and deactivated account all look the same.
            loginAttemptLimiter.recordFailure(attemptKey);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiErrorResponse.of(HttpStatus.UNAUTHORIZED.value(), "Unauthorized",
                            "E-mail ou senha inválidos"));
        }
        loginAttemptLimiter.reset(attemptKey);

        // Rotate the session id on sign-in so a pre-login session id can never be reused (fixation).
        if (request.getSession(false) != null) {
            request.changeSessionId();
        }
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);

        AuthenticatedUser user = ((SessionUser) authentication.getPrincipal()).getUser();
        return ResponseEntity.ok(UserWebMapper.toMeResponse(user));
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
    }

    @PostMapping("/change-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@CurrentUser AuthenticatedUser user, @Valid @RequestBody ChangePasswordRequest body) {
        changePasswordUseCase.change(user.getId(), body.currentPassword(), body.newPassword());
    }
}
