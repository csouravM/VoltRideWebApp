package com.voltride.client;

import com.voltride.dto.response.VehicleResponseDTO;
import com.voltride.exception.VehicleNotFoundException;
import com.voltride.exception.VehicleServiceException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class RestVehicleClient implements VehicleClient{

    private final RestClient restClient;

    public RestVehicleClient(
            RestClient.Builder builder,
            @Value("${vehicle-service.base-url}") String baseUrl) {

        this.restClient = builder
                .baseUrl(baseUrl)
                .build();
    }

    @Override
    public VehicleResponseDTO getVehicleById(String vehicleId) {
        try{
            VehicleResponseDTO vehicle = restClient
                    .get()
                    .uri("/api/vehicles/{id}", vehicleId)
                    .retrieve()
                    .body(VehicleResponseDTO.class);
            if (vehicle == null) {
                throw new VehicleServiceException(
                        "Empty response from Vehicle Service");
            }

            return vehicle;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new VehicleNotFoundException(vehicleId);

        } catch (ResourceAccessException ex) {
            throw new VehicleServiceException(
                    "Unable to connect to Vehicle Service", ex);

        } catch (RestClientException ex) {
            throw new VehicleServiceException(
                    "Error communicating with Vehicle Service", ex);
        }

    }
}
