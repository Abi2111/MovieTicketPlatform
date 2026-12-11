package com.moviebooking.show.mapper;

import com.moviebooking.show.dto.MovieDto;
import com.moviebooking.show.dto.ShowRequest;
import com.moviebooking.show.dto.ShowResponse;
import com.moviebooking.show.dto.TheaterDto;
import com.moviebooking.show.entity.Show;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ShowMapper {

    @Mapping(target = "id", source = "show.id")
    @Mapping(target = "movieId", source = "show.movieId")
    @Mapping(target = "movieTitle", source = "movie.title")
    @Mapping(target = "moviePoster", source = "movie.posterUrl")
    @Mapping(target = "movieDuration", source = "movie.duration")
    @Mapping(target = "genre", source = "movie.genre")
    @Mapping(target = "language", source = "show.language")
    @Mapping(target = "format", source = "show.format")
    @Mapping(target = "theaterId", source = "show.theaterId")
    @Mapping(target = "theaterName", source = "theater.name")
    @Mapping(target = "city", source = "theater.city")
    @Mapping(target = "totalSeats", source = "theater.totalSeats")
    @Mapping(target = "showTime", source = "show.showTime")
    @Mapping(target = "price", source = "show.price")
    @Mapping(target = "screenNo", source = "show.screenNo")
    ShowResponse toResponse(Show show, MovieDto movie, TheaterDto theater);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "city", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Show toEntity(ShowRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "city", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void update(ShowRequest request, @MappingTarget Show show);
}
