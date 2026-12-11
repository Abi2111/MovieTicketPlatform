package com.moviebooking.show.client;

import com.moviebooking.common.exception.ResourceNotFoundException;
import com.moviebooking.show.dto.TheaterDto;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class TheaterGateway {
    private final TheaterClient client;

    @Retry(name = "theaterService")
    @CircuitBreaker(name = "theaterService", fallbackMethod = "fallback")
    public TheaterDto getTheater(Long id) {
        try {
            return client.getTheater(id).getData();
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Theater not found with id " + id);
        }
    }

    public TheaterDto fallback(Long id, Throwable t) {
        if (t instanceof ResourceNotFoundException nf) throw nf;
        log.warn("theater-service unavailable for id {} -> {}", id, t.toString());
        return new TheaterDto(id, "Theater #" + id, "-", "-", 112);
    }
}
