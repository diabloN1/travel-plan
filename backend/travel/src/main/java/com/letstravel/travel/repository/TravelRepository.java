package com.letstravel.travel.repository;

import com.letstravel.travel.entity.Travel;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.Optional;
import java.util.UUID;

public interface TravelRepository extends JpaRepository<Travel, UUID> {

    @EntityGraph(attributePaths = {
            "destinations",
            "destinations.activities",
            "transportations",
            "transportations.fromDestination",
            "transportations.toDestination"
    })
    Optional<Travel> findWithDestinationsById(UUID id);

    @EntityGraph(attributePaths = "destinations")
    Page<Travel> findByManagerId(UUID managerId, Pageable pageable);
}