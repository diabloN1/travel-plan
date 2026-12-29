package com.letstravel.booking.dto;

import java.util.UUID;

public record BookingRequest(
    UUID departureId,
    Integer numberOfSeats
) {
}
