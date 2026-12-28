package com.voltride.client;

import com.voltride.dto.VehicleResponseDTO;

public interface VehicleClient {

    VehicleResponseDTO getVehicleById(String vehicleId);
}
