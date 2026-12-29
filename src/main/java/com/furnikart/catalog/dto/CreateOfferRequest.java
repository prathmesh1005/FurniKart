package com.furnikart.catalog.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record CreateOfferRequest(

        @NotNull
        @DecimalMin("0.01")
        BigDecimal offeredPrice

) {}