package com.voltride.controller;

import com.voltride.domain.Vehicle;
import com.voltride.dto.request.VehicleRequestDTO;
import com.voltride.dto.response.VehicleResponseDTO;
import com.voltride.mapper.VehicleMapper;
import com.voltride.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

}
