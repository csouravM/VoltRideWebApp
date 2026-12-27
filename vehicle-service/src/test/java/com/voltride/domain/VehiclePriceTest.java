package com.voltride.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.NullSource;

class VehiclePriceTest {

    private ElectricScooter scooter;

    private ElectricBike bike;

    @BeforeEach
    void setUp() {

        scooter = new ElectricScooter(
                "SC-001",
                "Ather",
                "450X",
                new BigDecimal("120.00"),
                95,
                "Kolkata",
                22,
                90,
                new GeoLocation(22.89, 88.42)
        );

        bike = new ElectricBike(
          "BK-001",
          "Hero Honda",
                "120X",
                new BigDecimal("150.0"),
                90,
                "Kolkata",
                7,
                true,
                new GeoLocation(22.89, 88.42)
        );
    }


    @Test
    void shouldNormalizeUpdatedRentalPrice(){

        //Arrange
        BigDecimal invalidPriceScooter = new BigDecimal("135.5");
        BigDecimal invalidPriceBike = new BigDecimal("175.0");

        //Act

        scooter.setRentalPricePerHour(invalidPriceScooter);
        bike.setRentalPricePerHour(invalidPriceBike);

        //  Assert
        assertEquals(new BigDecimal("135.50"), scooter.getRentalPricePerHour());
        assertEquals(new BigDecimal("175.00"), bike.getRentalPricePerHour());


        assertEquals(2, scooter.getRentalPricePerHour().scale());

        assertEquals(2,bike.getRentalPricePerHour().scale());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {
            "-100",
            "0",
            "120.567",
            "120.000"
    })
    void shouldRejectInvalidRentalPrice(String price) {

        // Arrange
        BigDecimal invalidPrice =
                price == null ? null : new BigDecimal(price);

        // Act and Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> scooter.setRentalPricePerHour(invalidPrice)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> bike.setRentalPricePerHour(invalidPrice)
        );

        // Verify previous valid prices remain unchanged
        assertEquals(
                new BigDecimal("120.00"),
                scooter.getRentalPricePerHour()
        );

        assertEquals(
                new BigDecimal("150.00"),
                bike.getRentalPricePerHour()
        );
    }
}