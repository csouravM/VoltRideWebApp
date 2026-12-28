package com.voltride.mapper;

import com.voltride.domain.RentalQuote;
import com.voltride.dto.RentalQuoteRequestDTO;
import com.voltride.dto.RentalQuoteResponseDTO;

public final class RentalQuoteMapper {
    private RentalQuoteMapper() {
    }

    public static RentalQuoteResponseDTO toResponse(RentalQuote quote){
        if(quote==null){
            throw new IllegalArgumentException("Rental quote must not be null");
        }
        return new RentalQuoteResponseDTO(
                quote.vehicleId(),
                quote.pricingPlan(),
                quote.startTime(),
                quote.endTime(),
                quote.duration().toString(),
                quote.pricingResult().billableUnits(),
                quote.pricingResult().applicableRate(),
                quote.pricingResult().totalPrice()
        );
    }
}
