
package com.furnikart.auth.service;

import com.furnikart.common.exception.UnauthorizedException;
import com.furnikart.user.dto.LoginRequest;
import com.furnikart.user.dto.LoginResponse;
import com.furnikart.user.entity.AccountStatus;
import com.furnikart.user.entity.Login;
import com.furnikart.user.repository.LoginRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final LoginRepository loginRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {

        // Normalize email
        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        // Find account
        Login login = loginRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UnauthorizedException(
                                "Invalid email or password"
                        )
                );

        // Verify password
        if (!passwordEncoder.matches(
                request.password(),
                login.getPassword())) {

            throw new UnauthorizedException(
                    "Invalid email or password"
            );
        }

        // Check account status
        if (login.getAccountStatus() != AccountStatus.ACTIVE) {

            throw new UnauthorizedException(
                    "Account is inactive or blocked"
            );
        }

        // Generate JWT token
        String token = jwtService.generateToken(login);

        // Return login response
        return new LoginResponse(
                login.getLoginId(),
                login.getEmail(),
                login.getRole(),
                token,
                "Bearer"
        );
    }
}
