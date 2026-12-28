package com.voltride.service;

import com.voltride.common.SortDirection;
import com.voltride.common.VehicleStatus;
import com.voltride.domain.ElectricBike;
import com.voltride.domain.ElectricScooter;
import com.voltride.domain.GeoLocation;
import com.voltride.domain.Vehicle;
import com.voltride.exception.DuplicateVehicleIdException;
import com.voltride.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class VehicleServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @InjectMocks
    private VehicleService vehicleService;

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
    void shouldNormalizeLocationForSortedSearch() {
        when(vehicleRepository.findVehiclesByLocationSortedByRate("Kolkata", SortDirection.ASC))
                .thenReturn(List.of(scooter, bike));
        assertEquals(List.of(scooter, bike), vehicleService.findVehicles(" Kolkata ", null, SortDirection.ASC));
        verify(vehicleRepository).findVehiclesByLocationSortedByRate("Kolkata", SortDirection.ASC);
    }

    @Test
    void shouldDelegateCombinedSortToRepository() {
        vehicleService.findVehicles(" Kolkata ", VehicleStatus.AVAILABLE, SortDirection.DESC);
        verify(vehicleRepository).findVehiclesByLocationAndStatusSortedByRate(
                "Kolkata", VehicleStatus.AVAILABLE, SortDirection.DESC);
    }

    @Test
    void shouldPassOtherStatusesToRadiusSearch() {
        GeoLocation origin = bike.getGeoLocation();
        vehicleService.findNearbyVehicles(origin, 2, VehicleStatus.RENTED);
        verify(vehicleRepository).findVehiclesByStatusWithinRadius(VehicleStatus.RENTED, origin, 2);
    }

    @Test
    void shouldRejectInvalidRadiusBeforeRepositoryAccess() {
        for (double radius : new double[]{0, -1, Double.NaN, Double.POSITIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class,
                    () -> vehicleService.findNearbyVehicles(bike.getGeoLocation(), radius, VehicleStatus.AVAILABLE));
        }
        verifyNoInteractions(vehicleRepository);
    }

    @Test
    void shouldRegisterVehicleSuccessfully() {

        // Arrange
        // scooter is initialized by @BeforeEach

        // Act
        vehicleService.registerVehicle(scooter);
        vehicleService.registerVehicle(bike);

        // Assert
        verify(vehicleRepository, times(1)).save(scooter);
        verify(vehicleRepository, times(1)).save(bike);
    }

    @Test
    void shouldRejectDuplicateVehicleRegistration(){

        //Arrange
        doThrow(new DuplicateVehicleIdException("SC-001")).when(vehicleRepository).save(scooter);
        doThrow(new DuplicateVehicleIdException("BK-001")).when(vehicleRepository).save(bike);

        //Act and Assert
        DuplicateVehicleIdException scooterException = assertThrows(
          DuplicateVehicleIdException.class,
                ()-> vehicleService.registerVehicle(scooter)
        );

        DuplicateVehicleIdException bikeException = assertThrows(
                DuplicateVehicleIdException.class,
                ()-> vehicleService.registerVehicle(bike)
        );

        assertEquals(
                "Vehicle already exists with ID: SC-001",
                scooterException.getMessage()
        );
        assertEquals(
                "Vehicle already exists with ID: BK-001",
                bikeException.getMessage()
        );


        verify(vehicleRepository, times(1)).save(scooter);
        verify(vehicleRepository, times(1)).save(bike);
    }

    @Test
    void shouldReturnVehicleWhenVehicleExists(){

        //Arrange
        when(vehicleRepository.findById("SC-001")).thenReturn(Optional.of(scooter));
        when(vehicleRepository.findById("BK-001")).thenReturn(Optional.of(bike));

        //Act
        Optional<Vehicle> scooterResult = vehicleService.getVehicleById("SC-001");
        Optional<Vehicle> bikeResult = vehicleService.getVehicleById("BK-001");

        //Assert
        assertTrue(scooterResult.isPresent());
        assertTrue(bikeResult.isPresent());

        assertSame(scooter, scooterResult.orElseThrow());
        assertSame(bike, bikeResult.orElseThrow());

        verify(vehicleRepository).findById("SC-001");
        verify(vehicleRepository).findById("BK-001");
    }

    @Test
    void shouldReturnEmptyWhenVehicleDoesNotExist() {

        // Arrange
        when(vehicleRepository.findById("SC-999"))
                .thenReturn(Optional.empty());

        when(vehicleRepository.findById("BK-999"))
                .thenReturn(Optional.empty());

        // Act
        Optional<Vehicle> scooterResult =
                vehicleService.getVehicleById("SC-999");

        Optional<Vehicle> bikeResult =
                vehicleService.getVehicleById("BK-999");

        // Assert
        assertTrue(scooterResult.isEmpty());
        assertTrue(bikeResult.isEmpty());

        verify(vehicleRepository).findById("SC-999");
        verify(vehicleRepository).findById("BK-999");
    }

    @Test
    void shouldNormalizeLocationBeforeSearchingVehicles() {

        // Arrange
        when(vehicleRepository.findVehiclesByLocation(anyString()))
                .thenReturn(List.of(scooter, bike));

        // Act
        List<Vehicle> result =
                vehicleService.findVehiclesByLocation("  Kolkata  ");

        // Assert
        assertEquals(2, result.size());

        assertEquals(List.of(scooter, bike), result);

        verify(vehicleRepository)
                .findVehiclesByLocation(eq("Kolkata"));
    }

    @Test
    void shouldPassCorrectVehicleDetailsToRepository() {

        // Arrange
        ArgumentCaptor<Vehicle> captor =
                ArgumentCaptor.forClass(Vehicle.class);

        // Act
        vehicleService.registerVehicle(scooter);
        vehicleService.registerVehicle(bike);

        // Assert
        verify(vehicleRepository, times(2))
                .save(captor.capture());

        List<Vehicle> capturedVehicles = captor.getAllValues();

        assertEquals(2, capturedVehicles.size());

        Vehicle capturedScooter = capturedVehicles.get(0);
        Vehicle capturedBike = capturedVehicles.get(1);

        // Verify scooter
        assertEquals("SC-001", capturedScooter.getVehicleId());
        assertEquals("Ather", capturedScooter.getBrand());
        assertEquals("450X", capturedScooter.getModel());

        assertEquals(
                new BigDecimal("120.00"),
                capturedScooter.getRentalPricePerHour()
        );

        // Verify bike
        assertEquals("BK-001", capturedBike.getVehicleId());
        assertEquals("Hero Honda", capturedBike.getBrand());
        assertEquals("120X", capturedBike.getModel());

        assertEquals(
                new BigDecimal("150.00"),
                capturedBike.getRentalPricePerHour()
        );
    }
}
