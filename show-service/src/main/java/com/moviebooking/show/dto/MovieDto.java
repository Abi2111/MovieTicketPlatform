package com.moviebooking.show.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor
public class MovieDto {
    private Long id;
    private String title;
    private String language;
    private String genre;
    private Integer duration;
    private Double rating;
    private String posterUrl;
    private List<String> languages;
    private List<String> formats;
}
