
package com.furnikart.user.dto;

import com.furnikart.user.entity.Gender;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record UpdateProfileRequest(

        @NotBlank
        @Size(max = 60)
        String firstName,

        @NotBlank
        @Size(max = 60)
        String lastName,

        @NotBlank
        @Pattern(regexp = "^[0-9]{10,15}$")
        String phone,

        @Past
        LocalDate dateOfBirth,

        Gender gender,

        String profileImage,

        String addressLine,

        String city,

        String state,

        String pincode

) {}
