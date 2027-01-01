package com.letstravel.travel.dto.response;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record TravelResponse(
        UUID id,
        UUID managerId,
        String title,
        String description,
        Integer maxSeats,
        LocalDateTime createdAt,
        List<DestinationResponse> destinations,
        List<TransportationResponse> transportations
) {}