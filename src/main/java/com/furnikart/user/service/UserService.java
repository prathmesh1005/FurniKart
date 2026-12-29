
package com.furnikart.user.service;

import com.furnikart.user.dto.*;

public interface UserService {

    UserResponse registerUser(RegisterRequest request);

    UserResponse getUserById(Long userId);

    UserResponse getMyProfile(String email);

    UserResponse updateProfile(
            String email,
            UpdateProfileRequest request
    );

    void changePassword(
            String email,
            ChangePasswordRequest request
    );
}
