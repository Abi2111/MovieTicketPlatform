package com.moviebooking.booking.client;

import com.moviebooking.booking.dto.ShowDto;
import com.moviebooking.common.exception.ResourceNotFoundException;
import com.moviebooking.common.exception.ServiceUnavailableException;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ShowGateway {
    private final ShowClient client;

    @Retry(name = "showService")
    @CircuitBreaker(name = "showService", fallbackMethod = "fallback")
    public ShowDto getShow(Long id) {
        try {
            return client.getShow(id).getData();
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Show not found with id " + id);
        }
    }

    public ShowDto fallback(Long id, Throwable t) {
        if (t instanceof ResourceNotFoundException nf) throw nf;
        log.error("show-service unavailable (show {}): {}", id, t.toString());
        throw new ServiceUnavailableException("Show service is temporarily unavailable, please try again shortly");
    }
}
