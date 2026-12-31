package com.voltride.service;

import com.voltride.common.PricingPlan;
import com.voltride.domain.RentalQuote;
//import com.voltride.domain.Vehicle;
//import com.voltride.exception.VehicleNotFoundException;
import com.voltride.pricing.DailyPricingStrategy;
import com.voltride.pricing.HourlyPricingStrategy;
import com.voltride.pricing.PricingResult;
import com.voltride.pricing.PricingStrategy;
//import com.voltride.repository.VehicleRepository;
import com.voltride.client.VehicleClient;
import com.voltride.dto.response.VehicleResponseDTO;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

@Service
public class RentalQuoteService {

    private final VehicleClient  vehicleClient ;

    public RentalQuoteService(VehicleClient  vehicleClient ) {
        this.vehicleClient  = vehicleClient;
    }

    public RentalQuote generateQuote(String vehicleId, LocalDateTime startTime, LocalDateTime endTime, PricingPlan pricingPlan) {

        validateRequest(vehicleId, startTime, endTime, pricingPlan);

        VehicleResponseDTO vehicle = vehicleClient.getVehicleById(vehicleId);

        // Step 3: Retrieve hourly rental rate

        BigDecimal hourlyRate = vehicle.rentalPricePerHour();
        // Step 4: Calculate duration

        Duration duration = Duration.between(startTime, endTime);

        // Step 5: Select pricing strategy

        PricingStrategy strategy =
                switch (pricingPlan) {
                    case HOURLY -> new HourlyPricingStrategy();
                    case DAILY -> new DailyPricingStrategy();
                };

        // Step 6: Execute pricing strategy

        PricingResult pricingResult = strategy.calculatePrice(duration, hourlyRate);

        // Step 7: Construct and return RentalQuote

        return new RentalQuote(vehicleId, pricingPlan, startTime, endTime, duration, pricingResult);
    }

    private static void validateRequest(String vehicleId, LocalDateTime startTime, LocalDateTime endTime, PricingPlan pricingPlan) {
        if (vehicleId == null || vehicleId.isBlank()) {
            throw new IllegalArgumentException("Vehicle ID must not be null or empty");
        }

        if (pricingPlan == null) {
            throw new IllegalArgumentException("Pricing Plan must not be null");
        }

        if (startTime == null) {
            throw new IllegalArgumentException("start time must not be null");
        }

        if (endTime == null) {
            throw new IllegalArgumentException("end time must not be null");
        }

        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException("End time must be after start time");
        }
    }
}