package com.voltride.service;

import com.voltride.common.BookingStatus;
import com.voltride.domain.Booking;
import com.voltride.repository.BookingRepository;
import com.voltride.client.VehicleClient;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final VehicleClient vehicleClient;


    public BookingService(BookingRepository bookingRepository, VehicleClient vehicleClient) {
        this.bookingRepository = bookingRepository;
        this.vehicleClient = vehicleClient;
    }

    public Booking createBooking(String customerId, String vehicleId, LocalDateTime startTime, LocalDateTime endTime) {

        Booking booking = new Booking(UUID.randomUUID(), customerId, vehicleId, startTime, endTime, BookingStatus.CONFIRMED);

        vehicleClient.getVehicleById(vehicleId);
        return bookingRepository.reserve(booking);
    }


}
