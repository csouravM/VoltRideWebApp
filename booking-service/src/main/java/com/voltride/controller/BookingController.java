package com.voltride.controller;

import com.voltride.domain.Booking;
import com.voltride.dto.request.BookingRequestDTO;
import com.voltride.dto.request.RentalQuoteRequestDTO;
import com.voltride.dto.response.BookingResponseDTO;
import com.voltride.dto.response.RentalQuoteResponseDTO;
import com.voltride.mapper.BookingMapper;
import com.voltride.mapper.RentalQuoteMapper;
import com.voltride.service.BookingService;
import com.voltride.service.RentalQuoteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final RentalQuoteService rentalQuoteService;

    private final BookingService bookingService;

    public BookingController(RentalQuoteService rentalQuoteService, BookingService bookingService) {
        this.rentalQuoteService = rentalQuoteService;
        this.bookingService = bookingService;
    }

    @PostMapping("/quotes")
    public ResponseEntity<RentalQuoteResponseDTO> generateQuote(@Valid @RequestBody RentalQuoteRequestDTO request) {

        RentalQuoteResponseDTO response = RentalQuoteMapper.toResponse(
                rentalQuoteService.generateQuote(
                        request.vehicleId(),
                        request.startTime(),
                        request.endTime(),
                        request.pricingPlan()
                )
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<BookingResponseDTO> createBooking(@Valid @RequestBody BookingRequestDTO request) {
        BookingResponseDTO response = BookingMapper.toResponse(
                bookingService.createBooking(
                        request.customerId(),
                        request.vehicleId(),
                        request.startTime(),
                        request.endTime()
                )
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);

    }
}
