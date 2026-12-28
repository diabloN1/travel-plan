package com.letstravel.travel.mapper;

import com.letstravel.travel.dto.request.TravelRequest;
import com.letstravel.travel.dto.response.TravelResponse;
import com.letstravel.travel.entity.Travel;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface TravelMapper {

    Travel toEntity(TravelRequest request);

    TravelResponse toResponse(Travel travel);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "managerId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "destinations", ignore = true)
    @Mapping(target = "departures", ignore = true)
    @Mapping(target = "transportations", ignore = true)
    void updateEntity(TravelRequest request, @MappingTarget Travel travel);
}