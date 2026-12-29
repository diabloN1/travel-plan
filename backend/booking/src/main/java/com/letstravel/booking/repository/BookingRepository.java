package com.letstravel.booking.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.letstravel.booking.entity.BookingEntity;
import com.letstravel.booking.entity.BookingStatus;

public interface BookingRepository extends JpaRepository<BookingEntity, UUID> {
    // Check if a booking exists for a given departureId and travelerId and status is not CANCELED
    boolean existsByDepartureIdAndTravelerIdAndStatusNot(UUID departureId, UUID travelerId, BookingStatus status);

    // Check if a booking exists for a given departureId and travelerId
    boolean existsByDepartureIdAndTravelerId(UUID departureId, UUID travelerId);

    List<BookingEntity> findByTravelerId(UUID travelerId);

    Optional<BookingEntity> findByIdAndTravelerId(UUID id, UUID travelerId);
}
