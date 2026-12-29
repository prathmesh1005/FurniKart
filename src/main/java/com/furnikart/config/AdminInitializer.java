
package com.furnikart.config;

import com.furnikart.user.entity.AccountStatus;
import com.furnikart.user.entity.Admin;
import com.furnikart.user.entity.Login;
import com.furnikart.user.entity.Role;

import com.furnikart.user.repository.AdminRepository;
import com.furnikart.user.repository.LoginRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
        name = "admin.initializer.enabled",
        havingValue = "true"
)
public class AdminInitializer implements CommandLineRunner {

    private final LoginRepository loginRepository;
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.email}")
    private String adminEmail;

    @Value("${admin.password}")
    private String adminPassword;

    @Override
    @Transactional
    public void run(String... args) {

        String email = adminEmail.trim()
                .toLowerCase(Locale.ROOT);

        if (email.isBlank()) {
            throw new IllegalStateException(
                    "Admin email must be configured"
            );
        }

        Login existingLogin = loginRepository
                .findByEmail(email)
                .orElse(null);

        // Prevent duplicate admin creation
        if (existingLogin != null) {

            if (existingLogin.getRole() != Role.ADMIN
                    || !adminRepository.existsById(
                    existingLogin.getLoginId())) {

                throw new IllegalStateException(
                        "Admin email belongs to an incompatible account"
                );
            }

            log.info("Admin account already exists");
            return;
        }

        if (adminPassword.length() < 12
                || adminPassword.getBytes(
                StandardCharsets.UTF_8).length > 72) {

            throw new IllegalStateException(
                    "Admin password must have at least 12 characters "
                            + "and must not exceed 72 bytes"
            );
        }

        // Create login credentials
        Login login = Login.builder()
                .email(email)
                .password(passwordEncoder.encode(adminPassword))
                .role(Role.ADMIN)
                .accountStatus(AccountStatus.ACTIVE)
                .build();

        Login savedLogin = loginRepository.save(login);

        // Create Admin record
        Admin admin = Admin.builder()
                .login(savedLogin)
                .build();

        adminRepository.save(admin);

        log.info("Admin account created successfully");
    }
}
