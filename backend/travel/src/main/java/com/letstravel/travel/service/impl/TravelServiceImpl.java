package com.letstravel.travel.service.impl;

import com.letstravel.common.exception.ForbiddenException;
import com.letstravel.travel.dto.request.TravelRequest;
import com.letstravel.travel.dto.response.TravelResponse;
import com.letstravel.travel.entity.Destination;
import com.letstravel.travel.entity.Travel;
import com.letstravel.travel.mapper.TravelMapper;
import com.letstravel.travel.repository.DestinationRepository;
import com.letstravel.travel.repository.TravelRepository;
import com.letstravel.travel.service.TravelService;

import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class TravelServiceImpl implements TravelService {

    private final TravelRepository travelRepository;
    private final DestinationRepository destinationRepository;
    private final TravelMapper travelMapper;

    @Override
    public TravelResponse create(TravelRequest request, UUID managerId) {

        Travel travel = travelMapper.toEntity(request);

        travel.setManagerId(managerId);

        List<Destination> destinations =
                destinationRepository.findAllById(request.destinationsIds());

        if (destinations.size() != request.destinationsIds().stream().distinct().count()) {
            throw new EntityNotFoundException("One or more destinations were not found");
        }

        // Only allow managers to use their own destinations.
        for (Destination destination : destinations) {
            if (!destination.getManagerId().equals(managerId)) {
                throw new ForbiddenException(
                        "You cannot use destinations belonging to another manager");
            }
        }

        travel.setDestinations(destinations);
        Travel saved = travelRepository.save(travel);

        return travelMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public TravelResponse getById(UUID id, Jwt jwt) {

        Travel travel = findById(id, jwt);
        return travelMapper.toResponse(travel);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TravelResponse> getByManager(
            Jwt jwt,
            UUID managerId,
            Pageable pageable) {

        validateAccessToManagerData(jwt, managerId);

        return travelRepository.findByManagerId(managerId, pageable)
                .map(travelMapper::toResponse);
    }

    @Override
    public TravelResponse update(
            UUID id,
            TravelRequest request,
            Jwt jwt) {

        Travel travel = findById(id, jwt);

        travelMapper.updateEntity(request, travel);

        List<Destination> destinations =
                destinationRepository.findAllById(request.destinationsIds());

        if (destinations.size() != request.destinationsIds().stream().distinct().count()) {
            throw new EntityNotFoundException("One or more destinations were not found");
        }

        for (Destination destination : destinations) {
            if (!destination.getManagerId().equals(travel.getManagerId())) {
                throw new ForbiddenException(
                        "You cannot use destinations belonging to another manager");
            }
        }

        travel.setDestinations(destinations);

        return travelMapper.toResponse(travelRepository.save(travel));
    }

    @Override
    public void delete(UUID id, Jwt jwt) {
        Travel travel = findById(id, jwt);
        travelRepository.delete(travel);
    }

    private Travel findById(UUID id, Jwt jwt) {

        Travel travel = travelRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Travel not found with ID: " + id));
        validateAccessToManagerData(jwt, travel.getManagerId());

        return travel;
    }

    private void validateAccessToManagerData(Jwt jwt, UUID managerId) {

        UUID currentId = UUID.fromString(jwt.getSubject());
        String role = jwt.getClaimAsString("role");

        if (!currentId.equals(managerId) && !"ADMIN".equals(role)) {
            throw new ForbiddenException(
                    "You do not have appropriate access for given action");
        }
    }
}