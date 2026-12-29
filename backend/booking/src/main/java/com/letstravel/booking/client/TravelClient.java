package com.letstravel.booking.client;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "travel-service", url = "${travel.service.url:http://localhost:8082}")
public interface TravelClient {
    @GetMapping("/api/departures/{departureId}")
    DepartureResponse getDepartureById(@PathVariable("departureId") UUID departureId);

    public record DepartureResponse(
        UUID id,
        String departureDate,
        String returnDate,
        BigDecimal price,
        Integer availableSeats,
        String status,
        boolean canceled
    ) {}
    
    @PatchMapping("/api/departures/{departureId}")
    void updateDepartureSeats(@PathVariable("departureId") UUID departureId,

     @RequestBody UpdateDepartureRequest request);
    public record UpdateDepartureRequest(
        Integer seatsToBeModified,
        SeatModificationType modificationType
    ) {}

    public enum SeatModificationType {
        INCREASE,
        DECREASE
    }
}
