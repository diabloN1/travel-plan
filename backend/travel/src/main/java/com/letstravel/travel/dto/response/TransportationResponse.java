package com.letstravel.travel.dto.response;

import java.util.UUID;

import com.letstravel.travel.entity.Transportation.TransportationType;

public record TransportationResponse(
        UUID id,
        TransportationType type,
        long duration,
        UUID fromDestinationId,
        String fromDestinationName,
        UUID toDestinationId,
        String toDestinationName) {
}