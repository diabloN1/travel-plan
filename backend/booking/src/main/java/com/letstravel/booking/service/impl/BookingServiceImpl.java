package com.letstravel.booking.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.letstravel.booking.client.TravelClient;
import com.letstravel.booking.dto.BookingRequest;
import com.letstravel.booking.dto.BookingResponse;
import com.letstravel.booking.dto.BookingSumary;
import com.letstravel.booking.entity.BookingEntity;
import com.letstravel.booking.entity.BookingStatus;
import com.letstravel.booking.entity.UpdateBookingStatusRequest;
import com.letstravel.booking.repository.BookingRepository;
import com.letstravel.booking.service.BookingSerice;
import com.letstravel.common.exception.*;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingSerice {
    private final BookingRepository bookingRepository;
    private final TravelClient travelClient;
    public BookingResponse book(BookingRequest request, UUID currentUserId) {
        final TravelClient.DepartureResponse departure = travelClient.getDepartureById(request.departureId());
        if (bookingRepository.existsByDepartureIdAndTravelerIdAndStatusNot(request.departureId(), currentUserId, BookingStatus.CANCELED)) {
            throw new BadRequestException("You have already booked this departure");
        }
        if (departure == null) {
            throw new NotFoundException("Departure not found");
        }
        if (departure.canceled()) {
            throw new NotFoundException("Departure is canceled");
        }
        if (departure.availableSeats() < request.numberOfSeats()) {
            throw new BadRequestException("Not enough available seats");
        }
        if (!departure.status().equals("SCHEDULED")) {
            throw new BadRequestException("Departure is not scheduled");
        }
        if (request.numberOfSeats() <= 0) {
            throw new BadRequestException("Number of seats must be greater than 0");
        }
        if (LocalDateTime.now().isAfter(LocalDateTime.parse(departure.departureDate()))) {
            throw new BadRequestException("Departure date has already passed");
        }
        //TODO: CHECK if the payement is successful before creating the booking

        BookingEntity booking = new BookingEntity();
        booking.setTravelerId(currentUserId);
        booking.setDepartureId(request.departureId());
        booking.setNumberOfTravelers(request.numberOfSeats());
        booking.setTotalAmount(departure.price().multiply(BigDecimal.valueOf(request.numberOfSeats())));
        booking.setStatus(BookingStatus.PENDING);
        booking.setBookedAt(LocalDateTime.now());
        bookingRepository.save(booking);

        //TODO: Publish an event to the travel service to update the available seats for the departure
        travelClient.updateDepartureSeats(departure.id(), new TravelClient.UpdateDepartureRequest(request.numberOfSeats(), TravelClient.SeatModificationType.DECREASE));

        BookingResponse response = new BookingResponse(
            booking.getId(),
            booking.getNumberOfTravelers(),
            booking.getStatus().name(),
            booking.getBookedAt().toString(),
            departure.departureDate(),
            departure.returnDate(),
            departure.status()
        );

        return response;
    }

    public List<BookingSumary> getAllBookings() {
        return bookingRepository.findAll().stream()
            .map(booking -> {
                return new BookingSumary(
                    booking.getId(),
                    booking.getNumberOfTravelers(),
                    booking.getStatus().name(),
                    booking.getBookedAt().toString()
                );
            })
            .toList();
    }

    public List<BookingSumary> getMyBookings(UUID travelerId) {
        return bookingRepository.findByTravelerId(travelerId).stream()
            .map(booking -> {
                return new BookingSumary(
                    booking.getId(),
                    booking.getNumberOfTravelers(),
                    booking.getStatus().name(),
                    booking.getBookedAt().toString()
                );
            })
            .toList();
    }

    public BookingResponse getBookingById(UUID bookingId, UUID travelerId) {
        BookingEntity booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new NotFoundException("Booking not found"));
        TravelClient.DepartureResponse departure = travelClient.getDepartureById(booking.getDepartureId());
        return new BookingResponse(
            booking.getId(),
            booking.getNumberOfTravelers(),
            booking.getStatus().name(),
            booking.getBookedAt().toString(),
            departure.departureDate(),
            departure.returnDate(),
            departure.status()
        );
    }

    public BookingResponse updateBookingStatus(UUID bookingId, UUID travelerId, UpdateBookingStatusRequest request) {
        BookingEntity booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> 
                new NotFoundException("Booking not found"
            ));
        if (booking.getTravelerId().equals(travelerId) && booking.getStatus() != BookingStatus.CANCELED) {
            throw new UnauthorizedException("You are not authorized to update this booking");
        }
        if (booking.getStatus() == BookingStatus.CANCELED) {
            throw new BadRequestException("Booking is already canceled");
        }
        // if (booking.getStatus() != BookingStatus.PENDING && request.status() == BookingStatus.PENDING) {
        //     throw new BadRequestException("Booking is already confirmed");
        // }
        if (!BookingStatus.CONFIRMED.equals(request.status()) ) {
            //TODO: publish an event to the travel service to update the available seats for the departure
            travelClient.updateDepartureSeats(booking.getDepartureId(), new TravelClient.UpdateDepartureRequest(
                booking.getNumberOfTravelers(), TravelClient.SeatModificationType.DECREASE
            ));
        }
        booking.setStatus(request.status());
        bookingRepository.save(booking);

        TravelClient.DepartureResponse departure = travelClient.getDepartureById(booking.getDepartureId());
        return new BookingResponse(
            booking.getId(),
            null,
            booking.getStatus().name(),
            null,
            null,
            null,
            departure.status()
        );

    }

    public void deleteBooking(UUID bookingId) {
        BookingEntity booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new NotFoundException("Booking not found"));
        travelClient.updateDepartureSeats(booking.getDepartureId(), new TravelClient.UpdateDepartureRequest(booking.getNumberOfTravelers(), TravelClient.SeatModificationType.INCREASE));
        bookingRepository.delete(booking);
    }
}
