package com.letstravel.travel.dto.request;

import java.time.Duration;
import java.util.UUID;

import com.letstravel.travel.entity.Transportation.TransportationType;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record TransportationRequest(

        @NotNull TransportationType type,

        @NotNull @PositiveOrZero Duration duration,

        @NotNull UUID fromDestinationId,

        @NotNull UUID toDestinationId

) {
}