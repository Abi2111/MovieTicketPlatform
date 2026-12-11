package com.moviebooking.movie.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor
public class MovieResponse {
    private Long id;
    private String title;
    private String language;
    private String genre;
    private Integer duration;
    private Double rating;
    private LocalDate releaseDate;
    private String posterUrl;
    private String description;
    private List<String> languages;
    private List<String> formats;
}
