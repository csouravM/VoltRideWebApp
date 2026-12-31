package com.voltride.dto.request;

import com.voltride.common.PricingPlan;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record RentalQuoteRequestDTO (
        @NotBlank String vehicleId,
        @NotNull LocalDateTime startTime,
        @NotNull LocalDateTime endTime,
        @NotNull PricingPlan pricingPlan
        ){ }
