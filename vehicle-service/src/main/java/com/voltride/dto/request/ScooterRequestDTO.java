package com.voltride.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ScooterRequestDTO(

        @NotBlank String vehicleId,

        @NotBlank String brand,

        @NotBlank String model,

        @NotNull @Positive
        @Digits(integer = 10, fraction = 2,
                message = "Rental price must have at most 10 integer digits and 2 decimal places")
        BigDecimal rentalPricePerHour,

        @NotNull @Min(0) @Max(100) Integer batteryPercentage,

        @NotBlank String location,

        @NotNull @DecimalMin("-90") @DecimalMax("90") BigDecimal latitude,

        @NotNull @DecimalMin("-180") @DecimalMax("180") BigDecimal longitude,

        @NotNull @PositiveOrZero Integer storageCapacityLitres,

        @NotNull @Positive Integer maxSpeedKmph

) implements VehicleRequestDTO {}