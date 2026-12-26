package com.voltride.dto.response;

import com.voltride.common.VehicleStatus;
import java.math.BigDecimal;

public record VehicleResponseDTO(
        String vehicleId,
        String vehicleType,
        String brand,
        String model,
        BigDecimal rentalPricePerHour,
        int batteryPercentage,
        String location,
        double latitude,
        double longitude,
        VehicleStatus status
) {}