package com.furnikart.catalog.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.furnikart.catalog.entity.OfferStatus;

public record OfferResponse(

        Long offerId,

        Long listingId,

        Long buyerId,

        BigDecimal offeredPrice,

        OfferStatus status,

        LocalDateTime createdAt

) {}