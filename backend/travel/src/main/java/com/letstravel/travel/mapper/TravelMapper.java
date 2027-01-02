package com.letstravel.travel.mapper;

import com.letstravel.travel.dto.request.TravelRequest;
import com.letstravel.travel.dto.response.TravelResponse;
import com.letstravel.travel.dto.response.TransportationResponse;
import com.letstravel.travel.entity.Travel;
import com.letstravel.travel.entity.Transportation;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface TravelMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "managerId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "destinations", ignore = true)
    @Mapping(target = "departures", ignore = true)
    @Mapping(target = "transportations", ignore = true)
    Travel toEntity(TravelRequest request);

    TravelResponse toResponse(Travel travel);

    @Mapping(target = "fromDestinationId", source = "fromDestination.id")
    @Mapping(target = "fromDestinationName", source = "fromDestination.name")
    @Mapping(target = "toDestinationId", source = "toDestination.id")
    @Mapping(target = "toDestinationName", source = "toDestination.name")
    @Mapping(target = "duration", expression = "java(transportation.getDuration().toMinutes())")
    TransportationResponse toTransportationResponse(Transportation transportation);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "managerId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "destinations", ignore = true)
    @Mapping(target = "departures", ignore = true)
    @Mapping(target = "transportations", ignore = true)
    void updateEntity(TravelRequest request, @MappingTarget Travel travel);
}