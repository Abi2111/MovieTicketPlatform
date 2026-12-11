package com.moviebooking.booking.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BookingEvent(Type type, Long bookingId, String email, String userName, String movieTitle,
                           String theaterName, LocalDateTime showTime, String seats, BigDecimal amount, String variant) {
    public enum Type { CONFIRMED, CANCELLED, REMINDER }
}
