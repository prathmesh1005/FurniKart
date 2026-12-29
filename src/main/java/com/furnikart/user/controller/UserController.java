
package com.furnikart.user.controller;

import com.furnikart.common.exception.UnauthorizedException;
import com.furnikart.user.dto.*;
import com.furnikart.user.entity.Login;
import com.furnikart.user.entity.Role;
import com.furnikart.user.repository.LoginRepository;
import com.furnikart.user.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final LoginRepository loginRepository;

    // Get own profile
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMyProfile(
            Authentication authentication) {

        return ResponseEntity.ok(
                userService.getMyProfile(
                        authentication.getName()
                )
        );
    }

    // Get user by ID
    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable Long userId,
            Authentication authentication) {

        Login login = loginRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new UnauthorizedException(
                                "Invalid account"
                        )
                );

        if (login.getRole() != Role.ADMIN
                && !login.getLoginId().equals(userId)) {

            throw new AccessDeniedException(
                    "You cannot access another user's profile"
            );
        }

        return ResponseEntity.ok(
                userService.getUserById(userId)
        );
    }

    // Update own profile
    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateProfile(
            @Valid @RequestBody UpdateProfileRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                userService.updateProfile(
                        authentication.getName(),
                        request
                )
        );
    }

    // Change password
    @PutMapping("/me/password")
    public ResponseEntity<Map<String, String>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            Authentication authentication) {

        userService.changePassword(
                authentication.getName(),
                request
        );

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "Password changed successfully"
                )
        );
    }
}
