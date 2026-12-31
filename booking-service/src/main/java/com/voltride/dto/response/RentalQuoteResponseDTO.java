package com.voltride.dto.response;

import com.voltride.common.PricingPlan;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RentalQuoteResponseDTO(
    String vehicleId,
    PricingPlan pricingPlan,
    LocalDateTime startTime,
    LocalDateTime endTime,
    String duration,
    long billableUnits,
    BigDecimal applicableRate,
    BigDecimal totalPrice
) { }
