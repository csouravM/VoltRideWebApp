package com.voltride.dto.request;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        property = "vehicleType"
)
@JsonSubTypes({
        @JsonSubTypes.Type(
                value = ScooterRequestDTO.class,
                name = "SCOOTER"
        ),
        @JsonSubTypes.Type(
                value = BikeRequestDTO.class,
                name = "BIKE"
        )
})
public sealed interface VehicleRequestDTO permits BikeRequestDTO, ScooterRequestDTO {
}
