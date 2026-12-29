
package com.furnikart.admin.dto;

import com.furnikart.user.entity.AccountStatus;
import com.furnikart.user.entity.Role;

public record AdminUserResponse(

        Long userId,
        String email,
        String firstName,
        String lastName,
        String phone,
        String city,
        String state,
        Role role,
        AccountStatus accountStatus

) {}
