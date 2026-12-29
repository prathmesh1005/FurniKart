
package com.furnikart.admin.service.impl;

import com.furnikart.admin.dto.AdminUserResponse;
import com.furnikart.admin.service.AdminService;

import com.furnikart.common.exception.BadRequestException;
import com.furnikart.common.exception.ResourceNotFoundException;

import com.furnikart.user.entity.AccountStatus;
import com.furnikart.user.entity.Login;
import com.furnikart.user.entity.Role;
import com.furnikart.user.entity.UserProfile;

import com.furnikart.user.repository.LoginRepository;
import com.furnikart.user.repository.UserProfileRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final LoginRepository loginRepository;
    private final UserProfileRepository userProfileRepository;

    // Get all registered users
    @Override
    @Transactional(readOnly = true)
    public List<AdminUserResponse> getAllUsers() {

        return userProfileRepository.findAll()
                .stream()
                .filter(profile ->
                        profile.getLogin().getRole() == Role.USER)
                .map(this::mapToAdminUserResponse)
                .toList();
    }

    // Get individual user
    @Override
    @Transactional(readOnly = true)
    public AdminUserResponse getUserById(Long userId) {

        return mapToAdminUserResponse(
                findUserProfile(userId)
        );
    }

    // Block user
    @Override
    @Transactional
    public AdminUserResponse blockUser(Long userId) {

        Login login = findManageableAccount(userId);

        UserProfile userProfile = findUserProfile(userId);

        if (login.getAccountStatus() == AccountStatus.BLOCKED) {

            throw new BadRequestException(
                    "User is already blocked"
            );
        }

        if (login.getAccountStatus() != AccountStatus.ACTIVE) {

            throw new BadRequestException(
                    "Only active users can be blocked"
            );
        }

        login.setAccountStatus(AccountStatus.BLOCKED);

        loginRepository.save(login);

        return mapToAdminUserResponse(userProfile);
    }

    // Unblock user
    @Override
    @Transactional
    public AdminUserResponse unblockUser(Long userId) {

        Login login = findManageableAccount(userId);

        UserProfile userProfile = findUserProfile(userId);

        if (login.getAccountStatus() != AccountStatus.BLOCKED) {

            throw new BadRequestException(
                    "User is not blocked"
            );
        }

        login.setAccountStatus(AccountStatus.ACTIVE);

        loginRepository.save(login);

        return mapToAdminUserResponse(userProfile);
    }

    // Find account and prevent admin modification
    private Login findManageableAccount(Long userId) {

        Login login = loginRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + userId
                        )
                );

        if (login.getRole() != Role.USER) {

            throw new BadRequestException(
                    "Administrator accounts cannot be modified"
            );
        }

        return login;
    }

    // Find user profile
    private UserProfile findUserProfile(Long userId) {

        return userProfileRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User profile not found with ID: " + userId
                        )
                );
    }

    // Entity to DTO mapping
    private AdminUserResponse mapToAdminUserResponse(
            UserProfile profile) {

        return new AdminUserResponse(
                profile.getUserId(),
                profile.getLogin().getEmail(),
                profile.getFirstName(),
                profile.getLastName(),
                profile.getPhone(),
                profile.getCity(),
                profile.getState(),
                profile.getLogin().getRole(),
                profile.getLogin().getAccountStatus()
        );
    }
}
