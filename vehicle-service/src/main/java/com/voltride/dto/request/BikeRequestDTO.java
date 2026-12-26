package com.voltride.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record BikeRequestDTO(
        @NotBlank String vehicleId,

        @NotBlank String brand,

        @NotBlank String model,

        @NotNull @Positive BigDecimal rentalPricePerHour,

        @NotNull @Min(0) @Max(100) Integer batteryPercentage,

        @NotBlank String location,

        @NotNull @DecimalMin("-90") @DecimalMax("90") BigDecimal latitude,

        @NotNull @DecimalMin("-180") @DecimalMax("180") BigDecimal longitude,

        @NotNull @Min(1) Integer numberOfGears,

        @NotNull Boolean pedalAssist

) implements VehicleRequestDTO {}
