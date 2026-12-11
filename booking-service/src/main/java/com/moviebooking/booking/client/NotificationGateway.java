package com.moviebooking.booking.client;

import com.moviebooking.booking.dto.BookingDtos.NotificationRequest;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationGateway {
    private final NotificationClient client;

    @Retry(name = "notificationService")
    @CircuitBreaker(name = "notificationService", fallbackMethod = "fallback")
    public void send(NotificationRequest request) {
        client.send(request);
    }

    /** Notifications are best-effort: a failure must never break a booking. */
    public void fallback(NotificationRequest request, Throwable t) {
        log.warn("Notification to {} skipped: {}", request.to(), t.toString());
    }
}
