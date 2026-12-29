package com.letstravel.booking.dto;

import java.util.UUID;

public record BookingSumary(
    UUID bookingId,
    Integer numberOfSeats,
    String status,
    String bookedAt
) {
}
