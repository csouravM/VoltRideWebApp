package com.voltride.mapper;

import com.voltride.common.VehicleStatus;
import com.voltride.domain.ElectricBike;
import com.voltride.domain.ElectricScooter;
import com.voltride.dto.request.BikeRequestDTO;
import com.voltride.dto.request.ScooterRequestDTO;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

public class VehicleMapperTest {

    @Test
    void shouldConvertScooterRequestToElectricScooter(){

        //Arrange
        ScooterRequestDTO request = new ScooterRequestDTO(
                "SC-001",
                "Ather",
                "450X",
                new BigDecimal("120.0"),
                95,
                "Kolkata",
                new BigDecimal("22.89"),
                new BigDecimal("88.42"),
                22,
                90
        );

        //Act
        ElectricScooter scooter = VehicleMapper.toScooter(request);

        //Assert
        assertNotNull(scooter);
        assertEquals("SC-001", scooter.getVehicleId());
        assertEquals("Ather", scooter.getBrand());
        assertEquals("450X", scooter.getModel());

        assertEquals(
                new BigDecimal("120.00"),
                scooter.getRentalPricePerHour()
        );
        assertEquals(2, scooter.getRentalPricePerHour().scale());

        assertEquals(95, scooter.getBatteryPercentage());
        assertEquals("Kolkata", scooter.getLocation());

        assertEquals(22, scooter.getStorageCapacityLitres());
        assertEquals(90, scooter.getMaxSpeedKmph());

        assertEquals(VehicleStatus.AVAILABLE, scooter.getStatus());

        assertEquals(22.89, scooter.getGeoLocation().latitude(), 0.000001);

        assertEquals(88.42, scooter.getGeoLocation().longitude(), 0.000001);

        assertTrue(scooter.isHelmetIncluded());
    }

    @Test
    void shouldConvertBikeRequestToElectricBike() {

        // Arrange

        BikeRequestDTO request = new BikeRequestDTO(
                "BK-001",
                "Spender",
                "150X",
                new BigDecimal("150.0"),
                90,
                "Sodepur",
                new BigDecimal("22.89"),
                new BigDecimal("88.42"),
                7,
                true
        );
        // Act

        ElectricBike bike = VehicleMapper.toBike(request);

        // Assert
        assertNotNull(bike);
        assertEquals("BK-001", bike.getVehicleId());
        assertEquals("Spender", bike.getBrand());
        assertEquals("150X", bike.getModel());

        assertEquals(
                new BigDecimal("150.00"),
                bike.getRentalPricePerHour()
        );
        assertEquals(2, bike.getRentalPricePerHour().scale());

        assertEquals(90, bike.getBatteryPercentage());
        assertEquals("Sodepur", bike.getLocation());

        assertEquals(7, bike.getNumberOfGears());

        assertTrue(bike.isPedalAssist());

        assertEquals(VehicleStatus.AVAILABLE, bike.getStatus());

        assertEquals(22.89, bike.getGeoLocation().latitude(), 0.000001);

        assertEquals(88.42, bike.getGeoLocation().longitude(), 0.000001);

        assertTrue(bike.isHelmetIncluded());


    }
}
