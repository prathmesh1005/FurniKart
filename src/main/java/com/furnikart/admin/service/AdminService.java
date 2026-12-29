
package com.furnikart.admin.service;

import com.furnikart.admin.dto.AdminUserResponse;

import java.util.List;

public interface AdminService {

    List<AdminUserResponse> getAllUsers();

    AdminUserResponse getUserById(Long userId);

    AdminUserResponse blockUser(Long userId);

    AdminUserResponse unblockUser(Long userId);
}
