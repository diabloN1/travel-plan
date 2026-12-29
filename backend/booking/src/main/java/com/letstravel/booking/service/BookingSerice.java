package com.letstravel.booking.service;

import java.util.List;
import java.util.UUID;

import com.letstravel.booking.dto.BookingRequest;
import com.letstravel.booking.dto.BookingResponse;
import com.letstravel.booking.dto.BookingSumary;
import com.letstravel.booking.entity.UpdateBookingStatusRequest;

public interface BookingSerice {
    BookingResponse book(BookingRequest request, UUID currentUserId);
    List<BookingSumary> getMyBookings(UUID travelerId);
    BookingResponse getBookingById(UUID bookingId, UUID travelerId);
    BookingResponse updateBookingStatus(UUID bookingId, UUID travelerId, UpdateBookingStatusRequest request);
    void deleteBooking(UUID bookingId);
    List<BookingSumary> getAllBookings();
}
