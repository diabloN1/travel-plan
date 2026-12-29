package com.letstravel.booking.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.letstravel.booking.dto.BookingRequest;
import com.letstravel.booking.dto.BookingResponse;
import com.letstravel.booking.dto.BookingSumary;
import com.letstravel.booking.entity.UpdateBookingStatusRequest;
import com.letstravel.booking.service.BookingSerice;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {
    private final BookingSerice bookingService;
    
    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(
        @RequestBody BookingRequest bookingRequest,
        @AuthenticationPrincipal Jwt jwt
    ) {
        final UUID travelerId = getCurrentId(jwt);
        final BookingResponse result = bookingService.book(bookingRequest, travelerId);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<BookingSumary>> getAllBookings() {
        final List<BookingSumary> result = bookingService.getAllBookings();
        return ResponseEntity.status(HttpStatus.OK).body(result);
    }

    @GetMapping("/me")
    public ResponseEntity<List<BookingSumary>> getMyBookings(
        @AuthenticationPrincipal Jwt jwt
    ) {
        final UUID travelerId = getCurrentId(jwt);
        final List<BookingSumary> result = bookingService.getMyBookings(travelerId);
        return ResponseEntity.status(HttpStatus.OK).body(result);
    }

    @GetMapping("/{bookingId}")
    public ResponseEntity<BookingResponse> getBookingById(
        @AuthenticationPrincipal Jwt jwt,
        @PathVariable UUID bookingId
    ) {
        final UUID travelerId = getCurrentId(jwt);
        final BookingResponse result = bookingService.getBookingById(bookingId, travelerId);
        return ResponseEntity.status(HttpStatus.OK).body(result);
    }

    
    @GetMapping("manager/{travelerId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TRAVEL_MANAGER')")
    public ResponseEntity<List<BookingSumary>> getBookingsByTravelerId(
        @PathVariable UUID travelerId
    ) {
        final List<BookingSumary> result = bookingService.getMyBookings(travelerId);
        return ResponseEntity.status(HttpStatus.OK).body(result);
    }

    @PatchMapping("/{bookingId}")
    public ResponseEntity<BookingResponse> updateBookingStatus(
        @RequestBody UpdateBookingStatusRequest request,
        @AuthenticationPrincipal Jwt jwt,
        @PathVariable UUID bookingId
    ) {
        final UUID travelerId = getCurrentId(jwt);
        final BookingResponse result = bookingService.updateBookingStatus(bookingId, travelerId, request);
        return ResponseEntity.status(HttpStatus.OK).body(result);
    }

    @PreAuthorize("hasRole('TRAVEL_MANAGER') or hasRole('ADMIN')")
    @DeleteMapping("/{bookingId}")
    public ResponseEntity<Void> deleteBooking(
        @PathVariable UUID bookingId
    ) {
        bookingService.deleteBooking(bookingId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    

    private UUID getCurrentId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
