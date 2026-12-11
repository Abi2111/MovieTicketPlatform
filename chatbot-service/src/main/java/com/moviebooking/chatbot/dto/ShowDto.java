package com.moviebooking.chatbot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @NoArgsConstructor @AllArgsConstructor
public class ShowDto {
    private Long id;
    private Long movieId;
    private String movieTitle;
    private String theaterName;
    private String city;
    private LocalDateTime showTime;
    private String language;
    private String format;
    private BigDecimal price;
    private Integer screenNo;
}
