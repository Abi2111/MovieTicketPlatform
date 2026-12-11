package com.moviebooking.theater.mapper;

import com.moviebooking.theater.dto.TheaterRequest;
import com.moviebooking.theater.dto.TheaterResponse;
import com.moviebooking.theater.entity.Theater;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface TheaterMapper {
    TheaterResponse toResponse(Theater theater);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Theater toEntity(TheaterRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void update(TheaterRequest request, @MappingTarget Theater theater);
}
