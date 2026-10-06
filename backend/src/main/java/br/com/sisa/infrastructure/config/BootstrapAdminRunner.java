package br.com.sisa.infrastructure.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import br.com.sisa.application.usecases.account.BootstrapAdminUseCase;

/**
 * Creates the first administrator from configuration so a fresh install is not locked out.
 * Runs at every startup but never overwrites a password someone already chose.
 */
@Component
class BootstrapAdminRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(BootstrapAdminRunner.class);

    private final BootstrapAdminUseCase bootstrapAdminUseCase;
    private final String email;
    private final String name;
    private final String password;

    BootstrapAdminRunner(
            BootstrapAdminUseCase bootstrapAdminUseCase,
            @Value("${sisa.security.bootstrap-admin.email:}") String email,
            @Value("${sisa.security.bootstrap-admin.name:Administrador}") String name,
            @Value("${sisa.security.bootstrap-admin.password:}") String password) {
        this.bootstrapAdminUseCase = bootstrapAdminUseCase;
        this.email = email;
        this.name = name;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (email.isBlank()) {
            return;
        }
        if (password.isBlank()) {
            log.warn("SISA_BOOTSTRAP_ADMIN_EMAIL is set but SISA_BOOTSTRAP_ADMIN_PASSWORD is empty; skipping admin bootstrap");
            return;
        }
        bootstrapAdminUseCase.ensureAdmin(email, name, password);
        log.info("Bootstrap administrator ensured for {}", email);
    }
}
