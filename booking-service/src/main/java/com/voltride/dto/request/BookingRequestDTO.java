package com.voltride.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record BookingRequestDTO(
        @NotBlank String customerId,
        @NotBlank String vehicleId,
        @NotNull LocalDateTime startTime,
        @NotNull LocalDateTime endTime
) {}
