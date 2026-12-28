package com.voltride.service;

import com.voltride.common.VehicleStatus;
import com.voltride.domain.ElectricBike;
import com.voltride.domain.GeoLocation;
import com.voltride.domain.Vehicle;
import com.voltride.repository.impl.InMemoryVehicleRepository;
import com.voltride.util.DistanceCalculator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static com.voltride.common.SortDirection.ASC;
import static com.voltride.common.SortDirection.DESC;
import static com.voltride.common.VehicleStatus.AVAILABLE;
import static com.voltride.common.VehicleStatus.RENTED;
import static org.junit.jupiter.api.Assertions.*;

class VehicleSearchTest {
    private final VehicleService service = new VehicleService(new InMemoryVehicleRepository());
    private final GeoLocation origin = new GeoLocation(0, 0);

    private Vehicle register(String id, int rate, String location, VehicleStatus status, double longitude) {
        Vehicle bike = new ElectricBike(id, "Hero", "C5", BigDecimal.valueOf(rate), 90,
                location, 7, true, new GeoLocation(0, longitude));
        bike.setStatus(status);
        service.registerVehicle(bike);
        return bike;
    }

    @Test
    void sortsByPriceThenAscendingIdWithoutChangingStoredVehicles() {
        Vehicle z = register("Z", 60, "Naihati", AVAILABLE, 0);
        Vehicle a = register("A", 60, "Kolkata", AVAILABLE, 1);
        Vehicle cheaper = register("C", 20, "Naihati", RENTED, 2);
        List<Vehicle> before = service.getAllVehicles();

        assertEquals(List.of(cheaper, a, z), service.findVehicles(null, null, ASC));
        assertEquals(List.of(a, z, cheaper), service.findVehicles(null, null, DESC));
        assertEquals(before, service.getAllVehicles());
        assertEquals(new BigDecimal("60.00"), z.getRentalPricePerHour());
    }

    @Test
    void filtersBeforeSortingForEveryCombination() {
        Vehicle high = register("A", 70, "Naihati", AVAILABLE, 0);
        Vehicle low = register("B", 50, "Naihati", AVAILABLE, 1);
        Vehicle rented = register("C", 30, "Naihati", RENTED, 2);
        Vehicle other = register("D", 20, "Kolkata", AVAILABLE, 3);

        assertEquals(List.of(rented, low, high), service.findVehicles(" naihati ", null, ASC));
        assertEquals(List.of(other, low, high), service.findVehicles(null, AVAILABLE, ASC));
        assertEquals(List.of(low, high), service.findVehicles("Naihati", AVAILABLE, ASC));
        assertEquals(List.of(rented), service.findVehicles("Naihati", RENTED, DESC));
        assertEquals(List.of(rented), service.findVehicles(null, RENTED, ASC));
        assertEquals(List.of(rented), service.findVehicles("Naihati", RENTED, null));
        assertTrue(service.findVehicles("Kolkata", RENTED, ASC).isEmpty());
    }

    @Test
    void includesExactBoundaryButExcludesVehiclesBeyondIt() {
        Vehicle inside = register("A", 60, "A", AVAILABLE, 0.005);
        Vehicle edge = register("B", 70, "B", RENTED, 0.01);
        register("C", 80, "C", AVAILABLE, 0.02);
        double radius = DistanceCalculator.calculateDistance(origin, edge.getGeoLocation());
        assertEquals(1.111949266, radius, 1e-8);

        List<Vehicle> matches = service.findNearbyVehicles(origin, radius, null);
        assertEquals(2, matches.size());
        assertTrue(matches.containsAll(List.of(inside, edge)));
        assertEquals(List.of(inside), service.findNearbyVehicles(origin, Math.nextDown(radius), null));
        assertEquals(List.of(inside), service.findNearbyVehicles(origin, radius, AVAILABLE));
        assertEquals(List.of(edge), service.findNearbyVehicles(origin, radius, RENTED));
        assertTrue(service.findNearbyVehicles(origin, 0.1, null).isEmpty());
    }
}
