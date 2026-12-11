package com.moviebooking.chatbot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor
public class BookingDto {
    private Long id;
    private Long showId;
    private String movieTitle;
    private String theaterName;
    private Integer screenNo;
    private String language;
    private String format;
    private LocalDateTime showTime;
    private List<String> seats;
    private String bookingStatus;
}
