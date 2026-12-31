package com.voltride.client;

import com.voltride.dto.response.VehicleResponseDTO;

public interface VehicleClient {

    VehicleResponseDTO getVehicleById(String vehicleId);
}
