package com.moviebooking.chatbot.client;

import com.moviebooking.chatbot.dto.BookingDto;
import com.moviebooking.chatbot.dto.MovieDto;
import com.moviebooking.chatbot.dto.ShowDto;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/** Reads live data from the other services. Every call degrades to an empty list so the bot never crashes. */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataGateway {
    private final MovieClient movieClient;
    private final ShowClient showClient;
    private final BookingClient bookingClient;

    @CircuitBreaker(name = "movies", fallbackMethod = "moviesFallback")
    public List<MovieDto> movies() { return movieClient.list(50, "rating,desc").getData().getContent(); }
    public List<MovieDto> moviesFallback(Throwable t) { log.warn("movies unavailable: {}", t.toString()); return List.of(); }

    @CircuitBreaker(name = "shows", fallbackMethod = "showsFallback")
    public List<ShowDto> shows(String city, LocalDate date) { return showClient.list(city, date.toString(), 300).getData().getContent(); }
    public List<ShowDto> showsFallback(String city, LocalDate date, Throwable t) { log.warn("shows unavailable: {}", t.toString()); return List.of(); }

    @CircuitBreaker(name = "bookings", fallbackMethod = "bookingsFallback")
    public List<BookingDto> upcomingBookings(String authorization, int hours) { return bookingClient.upcoming(authorization, hours).getData(); }
    public List<BookingDto> bookingsFallback(String authorization, int hours, Throwable t) { log.warn("bookings unavailable: {}", t.toString()); return List.of(); }
}
