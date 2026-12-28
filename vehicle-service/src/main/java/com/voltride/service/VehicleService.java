package com.voltride.service;

import com.voltride.common.SortDirection;
import com.voltride.common.VehicleStatus;
import com.voltride.domain.GeoLocation;
import com.voltride.domain.Vehicle;
import com.voltride.repository.VehicleRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class VehicleService {
    private final VehicleRepository vehicleRepository;

    public VehicleService(VehicleRepository vehicleRepository) {
        if (vehicleRepository == null) {
            throw new IllegalArgumentException("Vehicle repository must not be null");
        }
        this.vehicleRepository = vehicleRepository;
    }

    public void registerVehicle(Vehicle vehicle) {
        vehicleRepository.save(vehicle);
    }

    public Optional<Vehicle> getVehicleById(String vehicleId) {
        return vehicleRepository.findById(vehicleId);
    }

    public List<Vehicle> getAllVehicles() {
        return vehicleRepository.findAll();
    }

    public boolean isVehicleRegistered(String vehicleId) {
        return vehicleRepository.existsById(vehicleId);
    }

    public int getVehicleCount() {
        return vehicleRepository.count();
    }

    public List<Vehicle> findAvailableVehicles() {
        return List.copyOf(vehicleRepository.findVehiclesByStatus(VehicleStatus.AVAILABLE));
    }

    public List<Vehicle> findVehiclesByLocation(String location) {
        String validatedLocation = validateVehicleLocation(location);
        return List.copyOf(vehicleRepository.findVehiclesByLocation(validatedLocation));
    }

    public List<Vehicle> findVehiclesByStatus(VehicleStatus status) {
        validateVehicleStatus(status);
        return List.copyOf(vehicleRepository.findVehiclesByStatus(status));
    }

    public List<Vehicle> findAvailableVehiclesByLocation(String location) {
        return findVehicles(location, VehicleStatus.AVAILABLE, null);
    }

    // A missing direction means the caller did not request sorting.
    public List<Vehicle> findVehicles(String location, VehicleStatus status, SortDirection direction) {
        if (direction != null) {
            return sortedCatalogue(location, status, direction);
        }
        if (location == null) {
            return status == null ? getAllVehicles() : findVehiclesByStatus(status);
        }
        List<Vehicle> localVehicles = findVehiclesByLocation(location);
        return status == null ? localVehicles : localVehicles.stream()
                .filter(vehicle -> vehicle.getStatus() == status)
                .toList();
    }

    private List<Vehicle> sortedCatalogue(String location, VehicleStatus status, SortDirection direction) {
        if (location == null) {
            return status == null ? getVehiclesSortedByRate(direction)
                    : List.copyOf(vehicleRepository.findVehiclesByStatusSortedByRate(status, direction));
        }
        return sortedByLocation(location, status, direction);
    }

    private List<Vehicle> sortedByLocation(String location, VehicleStatus status, SortDirection direction) {
        String place = validateVehicleLocation(location);
        return List.copyOf(status == null
                ? vehicleRepository.findVehiclesByLocationSortedByRate(place, direction)
                : vehicleRepository.findVehiclesByLocationAndStatusSortedByRate(place, status, direction));
    }

    public List<Vehicle> getVehiclesSortedByRate(SortDirection direction) {
        return List.copyOf(vehicleRepository.findVehiclesSortedByRate(direction));
    }

    public List<Vehicle> findAvailableVehiclesSortedByRate(SortDirection direction) {
        return sortedCatalogue(null, VehicleStatus.AVAILABLE, direction);
    }

    public List<Vehicle> findAvailableVehiclesByLocationSortedByRate(String location, SortDirection direction) {
        return sortedByLocation(location, VehicleStatus.AVAILABLE, direction);
    }

    public List<Vehicle> findNearbyVehicles(GeoLocation location, double radiusKm) {
        return findNearbyVehicles(location, radiusKm, null);
    }

    public List<Vehicle> findNearbyAvailableVehicles(GeoLocation location, double radiusKm) {
        return findNearbyVehicles(location, radiusKm, VehicleStatus.AVAILABLE);
    }

    public List<Vehicle> findNearbyVehicles(GeoLocation location, double radiusKm, VehicleStatus status) {
        validateRadius(radiusKm);
        validateSearchOrigin(location);
        return status == null
                ? vehicleRepository.findVehiclesWithinRadius(location, radiusKm)
                : vehicleRepository.findVehiclesByStatusWithinRadius(status, location, radiusKm);
    }

    private static void validateVehicleStatus(VehicleStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Vehicle Status must not be null");
        }
    }

    private static String validateVehicleLocation(String location) {
        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("Vehicle location must not be null or blank");
        }
        return location.strip();
    }

    private static void validateRadius(double radiusKm) {
        if (!Double.isFinite(radiusKm) || radiusKm <= 0.0) {
            throw new IllegalArgumentException("Please input a valid radius value");
        }
    }

    private static void validateSearchOrigin(GeoLocation location) {
        if (location == null) {
            throw new IllegalArgumentException("Search origin must not be null");
        }
    }


}
