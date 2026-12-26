package com.furnikart.user.dto;

import java.time.LocalDate;
import com.furnikart.user.entity.Gender;

public record UserResponse(
        Long userId,
        String email,
        String firstName,
        String lastName,
        String phone,
        LocalDate dateOfBirth,
        Gender gender,
        String city,
        String state
) {}