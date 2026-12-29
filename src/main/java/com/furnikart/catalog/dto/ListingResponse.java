package com.furnikart.catalog.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.furnikart.catalog.entity.ListingStatus;

public record ListingResponse(

        Long listingId,

        Long sellerId,

        String title,

        String description,

        BigDecimal price,

        String category,

        String condition,

        String brand,

        String material,

        String color,

        String city,

        String state,

        String imageUrl,

        ListingStatus status,

        LocalDateTime createdAt

) {}