
package com.furnikart.user.service.impl;

import com.furnikart.common.exception.BadRequestException;
import com.furnikart.common.exception.DuplicateResourceException;
import com.furnikart.common.exception.ResourceNotFoundException;

import com.furnikart.user.dto.*;
import com.furnikart.user.entity.*;
import com.furnikart.user.repository.LoginRepository;
import com.furnikart.user.repository.UserProfileRepository;
import com.furnikart.user.service.UserService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final LoginRepository loginRepository;
    private final UserProfileRepository userProfileRepository;
    private final PasswordEncoder passwordEncoder;

    // Register new user
    @Override
    @Transactional
    public UserResponse registerUser(RegisterRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (loginRepository.existsByEmail(email)) {
            throw new DuplicateResourceException(
                    "Email already registered"
            );
        }

        if (userProfileRepository.existsByPhone(request.phone())) {
            throw new DuplicateResourceException(
                    "Phone number already registered"
            );
        }

        validatePasswordLength(request.password());

        Login login = Login.builder()
                .email(email)
                .password(passwordEncoder.encode(request.password()))
                .role(Role.USER)
                .accountStatus(AccountStatus.ACTIVE)
                .build();

        Login savedLogin = loginRepository.save(login);

        UserProfile userProfile = UserProfile.builder()
                .login(savedLogin)
                .firstName(request.firstName())
                .lastName(request.lastName())
                .phone(request.phone())
                .dateOfBirth(request.dateOfBirth())
                .gender(request.gender())
                .addressLine(request.addressLine())
                .city(request.city())
                .state(request.state())
                .pincode(request.pincode())
                .build();

        UserProfile savedProfile =
                userProfileRepository.save(userProfile);

        return mapToUserResponse(savedProfile);
    }

    // Get user by ID
    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long userId) {

        return mapToUserResponse(findUserProfile(userId));
    }

    // Get currently logged-in user's profile
    @Override
    @Transactional(readOnly = true)
    public UserResponse getMyProfile(String email) {

        Login login = findLoginByEmail(email);

        return mapToUserResponse(
                findUserProfile(login.getLoginId())
        );
    }

    // Update user profile
    @Override
    @Transactional
    public UserResponse updateProfile(
            String email,
            UpdateProfileRequest request) {

        Login login = findLoginByEmail(email);

        UserProfile userProfile =
                findUserProfile(login.getLoginId());

        // Check whether phone belongs to another user
        if (userProfileRepository.existsByPhoneAndUserIdNot(
                request.phone(),
                userProfile.getUserId())) {

            throw new DuplicateResourceException(
                    "Phone number already registered"
            );
        }

        userProfile.setFirstName(request.firstName());
        userProfile.setLastName(request.lastName());
        userProfile.setPhone(request.phone());
        userProfile.setDateOfBirth(request.dateOfBirth());
        userProfile.setGender(request.gender());
        userProfile.setProfileImage(request.profileImage());
        userProfile.setAddressLine(request.addressLine());
        userProfile.setCity(request.city());
        userProfile.setState(request.state());
        userProfile.setPincode(request.pincode());

        UserProfile updatedProfile =
                userProfileRepository.save(userProfile);

        return mapToUserResponse(updatedProfile);
    }

    // Change password
    @Override
    @Transactional
    public void changePassword(
            String email,
            ChangePasswordRequest request) {

        Login login = findLoginByEmail(email);

        // Verify current password
        if (!passwordEncoder.matches(
                request.currentPassword(),
                login.getPassword())) {

            throw new BadRequestException(
                    "Current password is incorrect"
            );
        }

        // Check new password and confirmation
        if (!request.newPassword().equals(
                request.confirmPassword())) {

            throw new BadRequestException(
                    "New password and confirm password do not match"
            );
        }

        validatePasswordLength(request.newPassword());

        // Prevent reuse of current password
        if (passwordEncoder.matches(
                request.newPassword(),
                login.getPassword())) {

            throw new BadRequestException(
                    "New password must be different from current password"
            );
        }

        login.setPassword(
                passwordEncoder.encode(request.newPassword())
        );

        loginRepository.save(login);
    }

    // Find Login by email
    private Login findLoginByEmail(String email) {

        return loginRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Account not found"
                        )
                );
    }

    // Find UserProfile by ID
    private UserProfile findUserProfile(Long userId) {

        return userProfileRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + userId
                        )
                );
    }

    // BCrypt supports passwords up to 72 bytes
    private void validatePasswordLength(String password) {

        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new BadRequestException(
                    "Password must not exceed 72 bytes"
            );
        }
    }

    // Entity to DTO mapping
    private UserResponse mapToUserResponse(
            UserProfile userProfile) {

        return new UserResponse(
                userProfile.getUserId(),
                userProfile.getLogin().getEmail(),
                userProfile.getFirstName(),
                userProfile.getLastName(),
                userProfile.getPhone(),
                userProfile.getDateOfBirth(),
                userProfile.getGender(),
                userProfile.getProfileImage(),
                userProfile.getAddressLine(),
                userProfile.getCity(),
                userProfile.getState(),
                userProfile.getPincode()
        );
    }
}
