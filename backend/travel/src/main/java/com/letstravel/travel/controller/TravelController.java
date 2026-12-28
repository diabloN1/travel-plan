package com.letstravel.travel.controller;

import com.letstravel.travel.dto.request.TravelRequest;
import com.letstravel.travel.dto.response.TravelResponse;
import com.letstravel.travel.service.TravelService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/travels")
@RequiredArgsConstructor
public class TravelController {

    private final TravelService travelService;

    @PostMapping
    @PreAuthorize("hasRole('TRAVEL_MANAGER') or hasRole('ADMIN')")
    public ResponseEntity<TravelResponse> create(
            @Valid @RequestBody TravelRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        UUID managerId = UUID.fromString(jwt.getSubject());

        TravelResponse response = travelService.create(request, managerId);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('TRAVEL_MANAGER') or hasRole('ADMIN')")
    public ResponseEntity<TravelResponse> getById(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt) {

        return ResponseEntity.ok(
                travelService.getById(id, jwt));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('TRAVEL_MANAGER') or hasRole('ADMIN')")
    public ResponseEntity<Page<TravelResponse>> getMyTravels(
            @AuthenticationPrincipal Jwt jwt,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {

        UUID managerId = UUID.fromString(jwt.getSubject());

        return ResponseEntity.ok(
                travelService.getByManager(jwt, managerId, pageable));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('TRAVEL_MANAGER') or hasRole('ADMIN')")
    public ResponseEntity<TravelResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody TravelRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        return ResponseEntity.ok(
                travelService.update(id, request, jwt));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('TRAVEL_MANAGER') or hasRole('ADMIN')")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt) {

        travelService.delete(id, jwt);

        return ResponseEntity.noContent().build();
    }
}