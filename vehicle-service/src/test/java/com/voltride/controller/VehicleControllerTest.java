package com.voltride.controller;

import com.voltride.common.SortDirection;
import com.voltride.common.VehicleStatus;
import com.voltride.domain.ElectricBike;
import com.voltride.domain.ElectricScooter;
import com.voltride.domain.GeoLocation;
import com.voltride.domain.Vehicle;
import com.voltride.service.VehicleService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(VehicleController.class)
public class VehicleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VehicleService vehicleService;

    private static ElectricBike searchBike() {
        return new ElectricBike("BK-1", "Hero", "C5", new BigDecimal("60.00"), 95,
                "Naihati", 7, true, new GeoLocation(22.89, 88.42));
    }

    @Test
    void shouldDefaultToAscendingRateWithBothFilters() throws Exception {
        when(vehicleService.findVehicles("Naihati", VehicleStatus.AVAILABLE, SortDirection.ASC))
                .thenReturn(List.of(searchBike()));

        mockMvc.perform(get("/api/vehicles?location=Naihati&status=AVAILABLE&sortBy=rate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].vehicleId").value("BK-1"))
                .andExpect(jsonPath("$[0].vehicleType").value("BIKE"))
                .andExpect(jsonPath("$[0].rentalPricePerHour").value(60))
                .andExpect(jsonPath("$[0].status").value("AVAILABLE"));
        verify(vehicleService).findVehicles("Naihati", VehicleStatus.AVAILABLE, SortDirection.ASC);
    }

    @Test
    void shouldBindUnfilteredAndAscendingCatalogue() throws Exception {
        mockMvc.perform(get("/api/vehicles")).andExpect(status().isOk());
        mockMvc.perform(get("/api/vehicles?sortBy=rate&direction=asc")).andExpect(status().isOk());
        verify(vehicleService).findVehicles(null, null, null);
        verify(vehicleService).findVehicles(null, null, SortDirection.ASC);
    }

    @Test
    void shouldBindDescendingDirectionAndReturnEmptyArray() throws Exception {
        mockMvc.perform(get("/api/vehicles?sortBy=rate&direction=desc"))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
        verify(vehicleService).findVehicles(null, null, SortDirection.DESC);
    }

    @Test
    void shouldSupportCombinedFiltersWithoutSorting() throws Exception {
        mockMvc.perform(get("/api/vehicles?status=RENTED&location=Naihati"))
                .andExpect(status().isOk());
        verify(vehicleService).findVehicles("Naihati", VehicleStatus.RENTED, null);
    }

    @Test
    void shouldKeepLegacyListsAndIdLookup() throws Exception {
        when(vehicleService.getVehicleById("BK-1")).thenReturn(Optional.of(searchBike()));
        mockMvc.perform(get("/api/vehicles/all")).andExpect(status().isOk());
        mockMvc.perform(get("/api/vehicles/available")).andExpect(status().isOk());
        mockMvc.perform(get("/api/vehicles/BK-1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.vehicleId").value("BK-1"));
        verify(vehicleService).getAllVehicles();
        verify(vehicleService).findAvailableVehicles();
    }

    @Test
    void shouldRouteNearbyToDiscoveryAndMapResults() throws Exception {
        GeoLocation origin = new GeoLocation(22.89, 88.42);
        when(vehicleService.findNearbyVehicles(origin, 2, VehicleStatus.AVAILABLE))
                .thenReturn(List.of(searchBike()));
        mockMvc.perform(get("/api/vehicles/nearby?latitude=22.89&longitude=88.42&radiusKm=2&status=AVAILABLE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].vehicleType").value("BIKE"))
                .andExpect(jsonPath("$[0].latitude").value(22.89))
                .andExpect(jsonPath("$[0].status").value("AVAILABLE"));
        verify(vehicleService).findNearbyVehicles(origin, 2, VehicleStatus.AVAILABLE);
    }

    @Test
    void shouldAcceptCoordinateLimitsWithoutStatus() throws Exception {
        mockMvc.perform(get("/api/vehicles/nearby?latitude=-90&longitude=180&radiusKm=0.5"))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
        verify(vehicleService).findNearbyVehicles(new GeoLocation(-90, 180), 0.5, null);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "?sortBy=brand", "?sortBy=rate&direction=sideways", "?direction=desc",
            "?sortBy=", "?sortBy=rate&direction=", "?status=UNKNOWN", "?location=",
            "/nearby?longitude=0&radiusKm=1", "/nearby?latitude=0&radiusKm=1",
            "/nearby?latitude=0&longitude=0", "/nearby?latitude=abc&longitude=0&radiusKm=1",
            "/nearby?latitude=91&longitude=0&radiusKm=1", "/nearby?latitude=-91&longitude=0&radiusKm=1",
            "/nearby?latitude=0&longitude=181&radiusKm=1", "/nearby?latitude=0&longitude=-181&radiusKm=1",
            "/nearby?latitude=0&longitude=0&radiusKm=0", "/nearby?latitude=0&longitude=0&radiusKm=-1",
            "/nearby?latitude=NaN&longitude=0&radiusKm=1", "/nearby?latitude=0&longitude=Infinity&radiusKm=1",
            "/nearby?latitude=0&longitude=0&radiusKm=NaN", "/nearby?latitude=0&longitude=0&radiusKm=Infinity",
            "/nearby?latitude=0&longitude=0&radiusKm=-Infinity",
            "/nearby?latitude=0&longitude=0&radiusKm=1&status=UNKNOWN"
    })
    void shouldRejectBadSearchBeforeCallingService(String query) throws Exception {
        mockMvc.perform(get("/api/vehicles" + query))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").isNotEmpty());
        verifyNoInteractions(vehicleService);
    }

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
