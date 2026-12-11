package com.moviebooking.show.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Show enriched with movie + theater details (fetched through OpenFeign). */
@Data @NoArgsConstructor @AllArgsConstructor
public class ShowResponse {
    private Long id;
    private Long movieId;
    private String movieTitle;
    private String moviePoster;
    private Integer movieDuration;
    private String genre;
    private String language;     // language of THIS show
    private String format;       // 2D / 3D / IMAX / 4DX
    private Long theaterId;
    private String theaterName;
    private String city;
    private Integer totalSeats;
    private LocalDateTime showTime;
    private BigDecimal price;
    private Integer screenNo;
}
