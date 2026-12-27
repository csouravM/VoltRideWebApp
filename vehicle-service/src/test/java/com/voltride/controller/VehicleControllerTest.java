package com.voltride.controller;

import com.voltride.domain.ElectricBike;
import com.voltride.domain.ElectricScooter;
import com.voltride.domain.Vehicle;
import com.voltride.service.VehicleService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(VehicleController.class)
public class VehicleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VehicleService vehicleService;

    @Test
    void shouldRegisterScooterSuccessfully() throws Exception {

        // Arrange
        String requestBody = """
                {
                    "vehicleType": "SCOOTER",
                    "vehicleId": "SC-001",
                    "brand": "Ather",
                    "model": "450X",
                    "rentalPricePerHour": 120.00,
                    "batteryPercentage": 95,
                    "location": "Kolkata",
                    "latitude": 22.89,
                    "longitude": 88.42,
                    "storageCapacityLitres": 22,
                    "maxSpeedKmph": 90
                }
                """;

        // Act and Assert
        mockMvc.perform(
                        post("/api/vehicles")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.vehicleId").value("SC-001"))
                .andExpect(jsonPath("$.vehicleType").value("SCOOTER"))
                .andExpect(jsonPath("$.brand").value("Ather"))
                .andExpect(jsonPath("$.model").value("450X"))
                .andExpect(jsonPath("$.status").value("AVAILABLE"));

        ArgumentCaptor<Vehicle> captor =
                ArgumentCaptor.forClass(Vehicle.class);

        verify(vehicleService, times(1))
                .registerVehicle(captor.capture());

        Vehicle capturedVehicle = captor.getValue();

        ElectricScooter scooter = assertInstanceOf(
                ElectricScooter.class,
                capturedVehicle
        );

        assertEquals("SC-001", scooter.getVehicleId());
        assertEquals("Ather", scooter.getBrand());
        assertEquals("450X", scooter.getModel());

        assertEquals(
                new BigDecimal("120.00"),
                scooter.getRentalPricePerHour()
        );

        assertEquals(95, scooter.getBatteryPercentage());
        assertEquals(22, scooter.getStorageCapacityLitres());
        assertEquals(90, scooter.getMaxSpeedKmph());
    }

    @Test
    void shouldRegisterBikeSuccessfully() throws Exception {
        // Arrange
        String requestBody = """
                    {
                         "vehicleType": "BIKE",
                         "vehicleId": "BK-001",
                         "brand": "Hero Lectro",
                         "model": "C5",
                         "rentalPricePerHour": 60.00,
                         "batteryPercentage": 95,
                         "location": "Kolkata",
                         "latitude": 22.89,
                         "longitude": 88.42,
                         "numberOfGears": 7,
                         "pedalAssist": true
                     }
                """;
        // Act and Assert
            mockMvc.perform(
                    post("/api/vehicles")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody)
            )
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.vehicleId").value("BK-001"))
                    .andExpect(jsonPath("$.brand").value("Hero Lectro"))
                    .andExpect(jsonPath("$.model").value("C5"))
                    .andExpect(jsonPath("$.status").value("AVAILABLE"));

        // Verify captured vehicle
        ArgumentCaptor<Vehicle> captor =
                ArgumentCaptor.forClass(Vehicle.class);

        verify(vehicleService, times(1))
                .registerVehicle(captor.capture());

        Vehicle capturedVehicle = captor.getValue();

        ElectricBike bike = assertInstanceOf(
                ElectricBike.class,
                capturedVehicle
        );
        assertEquals("BK-001", bike.getVehicleId());
        assertEquals("Hero Lectro", bike.getBrand());
        assertEquals("C5", bike.getModel());

        assertEquals(
                new BigDecimal("60.00"),
                bike.getRentalPricePerHour()
        );

        assertEquals(95, bike.getBatteryPercentage());
        assertEquals(7, bike.getNumberOfGears());
        assertTrue(bike.isPedalAssist());
        assertTrue(bike.isHelmetIncluded());
    }
}
