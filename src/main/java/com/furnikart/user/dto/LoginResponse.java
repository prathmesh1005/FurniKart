package com.furnikart.user.dto;

import com.furnikart.user.entity.Role;

public record LoginResponse(

        Long userId,
        String email,
        Role role,
        String token,
        String tokenType

) {}