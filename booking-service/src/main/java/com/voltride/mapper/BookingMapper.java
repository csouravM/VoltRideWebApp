package com.voltride.mapper;

import com.voltride.domain.Booking;
import com.voltride.dto.response.BookingResponseDTO;

public final class BookingMapper {

    private BookingMapper() {
    }

    public static BookingResponseDTO toResponse(Booking booking){

        if(booking==null){
            throw new IllegalArgumentException("Booking must not be null");
        }
        return new BookingResponseDTO(
                booking.bookingId(),
                booking.customerId(),
                booking.vehicleId(),
                booking.startTime(),
                booking.endTime(),
                booking.status()
        );
    }
}
