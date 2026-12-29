
package com.furnikart.admin.controller;

import com.furnikart.admin.dto.AdminUserResponse;
import com.furnikart.admin.service.AdminService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    // Get all users
    @GetMapping("/users")
    public ResponseEntity<List<AdminUserResponse>> getAllUsers() {

        return ResponseEntity.ok(
                adminService.getAllUsers()
        );
    }

    // Get individual user
    @GetMapping("/users/{userId}")
    public ResponseEntity<AdminUserResponse> getUserById(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                adminService.getUserById(userId)
        );
    }

    // Block user
    @PatchMapping("/users/{userId}/block")
    public ResponseEntity<AdminUserResponse> blockUser(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                adminService.blockUser(userId)
        );
    }

    // Unblock user
    @PatchMapping("/users/{userId}/unblock")
    public ResponseEntity<AdminUserResponse> unblockUser(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                adminService.unblockUser(userId)
        );
    }
}
