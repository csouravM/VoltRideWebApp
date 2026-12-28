package com.voltride.controller;

import com.voltride.dto.RentalQuoteRequestDTO;
import com.voltride.dto.RentalQuoteResponseDTO;
import com.voltride.mapper.RentalQuoteMapper;
import com.voltride.service.RentalQuoteService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
public class RentalQuoteController {

    private final RentalQuoteService rentalQuoteService;

    public RentalQuoteController(RentalQuoteService rentalQuoteService) {
        this.rentalQuoteService = rentalQuoteService;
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
}
