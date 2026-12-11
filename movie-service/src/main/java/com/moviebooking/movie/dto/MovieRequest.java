package com.moviebooking.movie.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor
public class MovieRequest {
    @NotBlank(message = "Title is required") private String title;
    @NotBlank(message = "Language is required") private String language;
    @NotBlank(message = "Genre is required") private String genre;
    @NotNull @Min(value = 1, message = "Duration must be positive") private Integer duration;
    @NotNull @DecimalMin("0.0") @DecimalMax("10.0") private Double rating;
    @NotNull private LocalDate releaseDate;
    private String posterUrl;
    @Size(max = 2000) private String description;
    @NotEmpty(message = "At least one language is required") private List<String> languages;
    @NotEmpty(message = "At least one format is required") private List<String> formats;
}
