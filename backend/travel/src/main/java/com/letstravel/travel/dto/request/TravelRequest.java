package com.letstravel.travel.dto.request;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TravelRequest(

                @NotBlank @Size(max = 100) String title,

                @Size(max = 1000) String description,

                @Min(1) @Max(1000000) Integer maxSeats,

                List<UUID> destinationsIds,

                @Valid List<TransportationRequest> transportations

) {
}
