package com.letstravel.booking.dto;

import java.util.UUID;

public record BookingResponse(
    UUID bookingId,
    Integer numberOfSeats,
    String status,
    String bookedAt,
    String departureDate,
    String returnDate,
    String departureStatus
) {
}
