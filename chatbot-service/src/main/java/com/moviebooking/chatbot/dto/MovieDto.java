package com.moviebooking.chatbot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor
public class MovieDto {
    private Long id;
    private String title;
    private String genre;
    private String language;
    private Integer duration;
    private Double rating;
    private List<String> languages;
    private List<String> formats;
}
