package com.moviebooking.chatbot.service;

import com.moviebooking.chatbot.client.DataGateway;
import com.moviebooking.chatbot.dto.MovieDto;
import com.moviebooking.chatbot.dto.ShowDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Small TTL cache so each chat message does not hit three services. */
@Service
@RequiredArgsConstructor
public class ContextService {
    private static final long MOVIES_TTL_MS = 5 * 60_000L;
    private static final long SHOWS_TTL_MS = 2 * 60_000L;

    private record Cached<T>(long at, T value) {}

    private final DataGateway data;
    private volatile Cached<List<MovieDto>> movies = new Cached<>(0, List.of());
    private final Map<String, Cached<List<ShowDto>>> shows = new ConcurrentHashMap<>();

    public List<MovieDto> movies() {
        Cached<List<MovieDto>> c = movies;
        if (System.currentTimeMillis() - c.at() > MOVIES_TTL_MS) {
            List<MovieDto> fresh = data.movies();
            if (!fresh.isEmpty()) movies = c = new Cached<>(System.currentTimeMillis(), fresh);   // keep stale data if the call failed
        }
        return c.value();
    }

    /** Today's shows (past ones are filtered later by the prompt builder). */
    public List<ShowDto> todayShows(String city) {
        String key = city.toLowerCase();
        Cached<List<ShowDto>> c = shows.get(key);
        if (c == null || System.currentTimeMillis() - c.at() > SHOWS_TTL_MS) {
            List<ShowDto> fresh = data.shows(city, LocalDate.now());
            if (!fresh.isEmpty() || c == null) shows.put(key, c = new Cached<>(System.currentTimeMillis(), fresh));
        }
        return c.value();
    }
}
