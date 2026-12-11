package com.moviebooking.booking.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Subset of show-service's ShowResponse. */
@Data @NoArgsConstructor @AllArgsConstructor
public class ShowDto {
    private Long id;
    private Long movieId;
    private String movieTitle;
    private Long theaterId;
    private String theaterName;
    private Integer totalSeats;
    private LocalDateTime showTime;
    private BigDecimal price;
    private Integer screenNo;
    private String language;
    private String format;
    private String city;
}
