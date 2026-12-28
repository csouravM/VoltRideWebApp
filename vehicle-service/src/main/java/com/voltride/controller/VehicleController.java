package com.voltride.controller;

import com.voltride.common.SortDirection;
import com.voltride.common.VehicleStatus;
import com.voltride.domain.GeoLocation;
import com.voltride.domain.Vehicle;
import com.voltride.dto.request.VehicleRequestDTO;
import com.voltride.dto.response.VehicleResponseDTO;
import com.voltride.exception.InvalidVehicleSearchException;
import com.voltride.exception.VehicleNotFoundException;
import com.voltride.mapper.VehicleMapper;
import com.voltride.service.VehicleService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {
    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService){
        this.vehicleService = vehicleService;
    }

    @PostMapping
    public ResponseEntity<VehicleResponseDTO> registerVehicle(@Valid @RequestBody VehicleRequestDTO requestDTO){

        Vehicle vehicle = VehicleMapper.toVehicle(requestDTO);

        vehicleService.registerVehicle(vehicle);

        VehicleResponseDTO response = VehicleMapper.toResponse(vehicle);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehicleResponseDTO> getVehicleById(@PathVariable @NotBlank(message = "Vehicle ID must not be blank") String id) {

        Optional<Vehicle> retrievedVehicle = vehicleService.getVehicleById(id);

        Vehicle vehicle = retrievedVehicle.orElseThrow(() -> new VehicleNotFoundException(id));

        VehicleResponseDTO response = VehicleMapper.toResponse(vehicle);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/all")
    public ResponseEntity<List<VehicleResponseDTO>> getAllVehicles() {
        List<Vehicle> vehicleList = vehicleService.getAllVehicles();

        return ResponseEntity.ok(VehicleMapper.toResponseList(vehicleList));

    }

    @GetMapping("/available")
    public ResponseEntity<List<VehicleResponseDTO>> getAvailableVehicles() {
        List<Vehicle> vehicleList = vehicleService.findAvailableVehicles();

        return ResponseEntity.ok(VehicleMapper.toResponseList(vehicleList));

    }

    @GetMapping
    public ResponseEntity<List<VehicleResponseDTO>> getVehicles(
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String direction) {

        if (location != null && location.isBlank()) {
            throw new InvalidVehicleSearchException("location must not be blank");
        }
        List<Vehicle> vehicles = vehicleService.findVehicles(
                location, parseStatus(status), parseSort(sortBy, direction));
        return ResponseEntity.ok(VehicleMapper.toResponseList(vehicles));
    }

    @GetMapping("/nearby")
    public ResponseEntity<List<VehicleResponseDTO>> getNearbyVehicles(
            @RequestParam double latitude,
            @RequestParam double longitude,
            @RequestParam double radiusKm,
            @RequestParam(required = false) String status) {

        if (!Double.isFinite(radiusKm) || radiusKm <= 0) {
            throw new InvalidVehicleSearchException("radiusKm must be finite and greater than zero");
        }
        GeoLocation origin;
        try {
            origin = new GeoLocation(latitude, longitude);
        } catch (IllegalArgumentException ex) {
            throw new InvalidVehicleSearchException("Latitude must be within [-90, 90] and longitude within [-180, 180]");
        }
        List<Vehicle> vehicles = vehicleService.findNearbyVehicles(origin, radiusKm, parseStatus(status));
        return ResponseEntity.ok(VehicleMapper.toResponseList(vehicles));
    }

    private static VehicleStatus parseStatus(String status) {
        if (status == null) {
            return null;
        }
        try {
            return VehicleStatus.valueOf(status.trim());
        } catch (IllegalArgumentException ex) {
            throw new InvalidVehicleSearchException("Unsupported vehicle status");
        }
    }

    private static SortDirection parseSort(String sortBy, String direction) {
        if (sortBy == null && direction == null) {
            return null;
        }
        if (!"rate".equalsIgnoreCase(sortBy)) {
            throw new InvalidVehicleSearchException("Sorting requires sortBy=rate");
        }
        if (direction == null || "asc".equalsIgnoreCase(direction)) {
            return SortDirection.ASC;
        }
        if ("desc".equalsIgnoreCase(direction)) {
            return SortDirection.DESC;
        }
        throw new InvalidVehicleSearchException("direction must be asc or desc");
    }
}
