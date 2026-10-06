package br.com.sisa.application.services;

import java.util.UUID;

import org.springframework.stereotype.Service;

import br.com.sisa.application.ports.out.AccountRepository;
import br.com.sisa.application.ports.out.PasswordHasher;
import br.com.sisa.application.usecases.account.ChangePasswordUseCase;
import br.com.sisa.domain.account.PasswordPolicy;
import br.com.sisa.domain.account.UserNotFoundException;
import br.com.sisa.domain.account.WrongPasswordException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PasswordService implements ChangePasswordUseCase {

    private final AccountRepository accountRepository;
    private final PasswordHasher passwordHasher;

    @Override
    public void change(UUID userId, String currentPassword, String newPassword) {
        var credentials = accountRepository.findCredentialsById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId.toString()));

        if (credentials.passwordHash() == null || !passwordHasher.matches(currentPassword, credentials.passwordHash())) {
            throw new WrongPasswordException("Senha atual incorreta");
        }
        PasswordPolicy.validate(newPassword);
        if (newPassword.equals(currentPassword)) {
            throw new WrongPasswordException("A nova senha deve ser diferente da atual");
        }
        accountRepository.updatePassword(userId, passwordHasher.hash(newPassword), false);
    }
}
