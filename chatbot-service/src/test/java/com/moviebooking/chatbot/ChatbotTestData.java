package com.moviebooking.chatbot;

import com.moviebooking.chatbot.dto.BookingDto;
import com.moviebooking.chatbot.dto.MovieDto;
import com.moviebooking.chatbot.dto.ShowDto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

final class ChatbotTestData {
    private ChatbotTestData() {}

    static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 11, 15, 15);

    static List<MovieDto> movies() {
        return List.of(
                new MovieDto(1L, "Pushpa 2", "Action", "Telugu", 200, 8.4, List.of("Telugu", "Hindi"), List.of("2D", "3D", "IMAX")),
                new MovieDto(3L, "Devara", "Action", "Telugu", 176, 7.6, List.of("Telugu", "Hindi"), List.of("2D", "3D")),
                new MovieDto(6L, "Tandel", "Romance", "Telugu", 150, 7.4, List.of("Telugu", "Tamil"), List.of("2D")));
    }

    static List<ShowDto> shows() {
        return List.of(
                new ShowDto(10L, 1L, "Pushpa 2", "AMB Cinemas", "Hyderabad", NOW.withHour(22).withMinute(20), "Telugu", "IMAX", new BigDecimal("300"), 1),
                new ShowDto(11L, 3L, "Devara", "AAA Cinemas", "Hyderabad", NOW.withHour(16).withMinute(45), "Hindi", "3D", new BigDecimal("230"), 2),
                new ShowDto(12L, 6L, "Tandel", "PVR Nexus", "Hyderabad", NOW.withHour(11).withMinute(45), "Telugu", "2D", new BigDecimal("250"), 1)); // already over
    }

    static BookingDto booking(LocalDateTime showTime) {
        return new BookingDto(5L, 10L, "Pushpa 2", "AMB Cinemas", 2, "Telugu", "2D", showTime, List.of("B8", "B9"), "CONFIRMED");
    }
}
