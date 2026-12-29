package com.furnikart.catalog.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.*;

public record CreateListingRequest(

        @NotBlank
        @Size(max = 150)
        String title,

        @NotBlank
        @Size(max = 1000)
        String description,

        @NotNull
        @DecimalMin("0.01")
        BigDecimal price,

        @NotBlank
        String category,

        @NotBlank
        String condition,

        String brand,

        String material,

        String color,

        String city,

        String state,

        String imageUrl

) {}