package com.moviebooking.booking.dto;

import com.moviebooking.booking.entity.BookingStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public final class BookingDtos {
    private BookingDtos() {}

    public record CreateBookingRequest(@NotNull Long showId, @NotEmpty List<String> seats) {}

    public record PaymentRequest(@NotBlank @Pattern(regexp = "UPI|CARD|NETBANKING|WALLET",
            message = "method must be UPI, CARD, NETBANKING or WALLET") String method) {}

    /** seatStatus: seat label -> LOCKED | BOOKED. Seats missing from the map are available. */
    public record SeatMapResponse(Long showId, String movieTitle, String theaterName, Integer screenNo,
                                  LocalDateTime showTime, BigDecimal price, List<String> rows, int seatsPerRow,
                                  Map<String, String> seatStatus) {}

    public record NotificationRequest(String to, String type, String subject, String body) {}
}
