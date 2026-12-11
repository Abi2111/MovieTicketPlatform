package com.moviebooking.show.client;

import com.moviebooking.common.exception.ResourceNotFoundException;
import com.moviebooking.show.dto.MovieDto;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/** Resilient wrapper around the Feign client: Retry -> CircuitBreaker -> fallback. */
@Component
@RequiredArgsConstructor
@Slf4j
public class MovieGateway {
    private final MovieClient client;

    @Retry(name = "movieService")
    @CircuitBreaker(name = "movieService", fallbackMethod = "fallback")
    public MovieDto getMovie(Long id) {
        try {
            return client.getMovie(id).getData();
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Movie not found with id " + id);
        }
    }

    public MovieDto fallback(Long id, Throwable t) {
        if (t instanceof ResourceNotFoundException nf) throw nf;
        log.warn("movie-service unavailable for id {} -> {}", id, t.toString());
        return new MovieDto(id, "Movie #" + id, "-", "-", 0, 0.0, "placeholder.svg", java.util.List.of(), java.util.List.of());
    }
}
