package com.voltride.mapper;

import com.voltride.domain.*;
import com.voltride.dto.request.*;
import com.voltride.dto.response.VehicleResponseDTO;

import java.util.List;

public final class VehicleMapper {
    private VehicleMapper() {
    }
    public static ElectricScooter toScooter(
            ScooterRequestDTO request) {
        GeoLocation geoLocation = new GeoLocation(
                request.latitude().doubleValue(),
                request.longitude().doubleValue()
        );
        return new ElectricScooter(
                request.vehicleId(),
                request.brand(),
                request.model(),
                request.rentalPricePerHour(),
                request.batteryPercentage(),
                request.location(),
                request.storageCapacityLitres(),
                request.maxSpeedKmph(),
                geoLocation
        );
    }

    public static ElectricBike toBike(
            BikeRequestDTO request) {
        GeoLocation geoLocation = new GeoLocation(
                request.latitude().doubleValue(),
                request.longitude().doubleValue()
        );
        return new ElectricBike(
          request.vehicleId(),
          request.brand(),
          request.model(),
          request.rentalPricePerHour(),
          request.batteryPercentage(),
          request.location(),
          request.numberOfGears(),
          request.pedalAssist(),
          geoLocation
        );
    }

    public static VehicleResponseDTO toResponse(
            Vehicle vehicle) {
        String vehicleType;

        if (vehicle instanceof ElectricScooter) {
            vehicleType = "SCOOTER";
        } else if (vehicle instanceof ElectricBike) {
            vehicleType = "BIKE";
        } else {
            throw new IllegalArgumentException(
                    "Unsupported vehicle type");
        }

        return new VehicleResponseDTO(
                vehicle.getVehicleId(),
                vehicleType,
                vehicle.getBrand(),
                vehicle.getModel(),
                vehicle.getRentalPricePerHour(),
                vehicle.getBatteryPercentage(),
                vehicle.getLocation(),
                vehicle.getGeoLocation().latitude(),
                vehicle.getGeoLocation().longitude(),
                vehicle.getStatus()
        );
    }

    public static Vehicle toVehicle(VehicleRequestDTO request) {

        return switch (request) {
            case ScooterRequestDTO scooter -> toScooter(scooter);
            case BikeRequestDTO bike -> toBike(bike);
        };
    }

    public static List<VehicleResponseDTO> toResponseList(List<Vehicle> vehicleList){
        return vehicleList.stream().map(VehicleMapper::toResponse).toList();
    }
}
