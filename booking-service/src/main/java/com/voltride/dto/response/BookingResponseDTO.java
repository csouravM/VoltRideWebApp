package com.voltride.dto.response;

import com.voltride.common.BookingStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record BookingResponseDTO(
        UUID bookingId,
        String customerId,
        String vehicleId,
        LocalDateTime startTime,
        LocalDateTime endTime,
        BookingStatus status
) {}
