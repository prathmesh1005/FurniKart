
package com.furnikart.user.dto;

import com.furnikart.user.entity.Gender;

import java.time.LocalDate;

public record UserResponse(

        Long userId,
        String email,
        String firstName,
        String lastName,
        String phone,
        LocalDate dateOfBirth,
        Gender gender,
        String profileImage,
        String addressLine,
        String city,
        String state,
        String pincode

) {}
