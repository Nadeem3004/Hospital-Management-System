package com.hospital.auth.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.hospital.auth.entity.UserAccount;
import com.hospital.auth.entity.UserRole;
import com.hospital.auth.repository.UserAccountRepository;

@Component
public class AdminAccountInitializer implements CommandLineRunner {
    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;

    public AdminAccountInitializer(UserAccountRepository userAccountRepository,
                                   PasswordEncoder passwordEncoder,
                                   @Value("${app.bootstrap.admin-email:}") String email,
                                   @Value("${app.bootstrap.admin-password:}") String password) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (email.isBlank() && password.isBlank()) {
            return;
        }
        if (email.isBlank() || password.length() < 12) {
            throw new IllegalStateException("Set both BOOTSTRAP_ADMIN_EMAIL and a 12-character BOOTSTRAP_ADMIN_PASSWORD");
        }
        if (!userAccountRepository.existsByEmailIgnoreCase(email)) {
            userAccountRepository.save(new UserAccount(email.trim().toLowerCase(java.util.Locale.ROOT),
                    passwordEncoder.encode(password), UserRole.ADMIN));
        }
    }
}
