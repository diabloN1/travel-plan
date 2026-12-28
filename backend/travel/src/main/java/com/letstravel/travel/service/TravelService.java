package com.letstravel.travel.service;

import com.letstravel.travel.dto.request.TravelRequest;
import com.letstravel.travel.dto.response.TravelResponse;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.UUID;

public interface TravelService {

    TravelResponse create(TravelRequest request, UUID managerId);

    TravelResponse getById(UUID id, Jwt jwt);

    Page<TravelResponse> getByManager(Jwt jwt, UUID managerId, Pageable pageable);

    TravelResponse update(UUID id, TravelRequest request, Jwt jwt);

    void delete(UUID id, Jwt jwt);
}