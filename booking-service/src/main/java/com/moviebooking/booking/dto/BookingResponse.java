package com.moviebooking.booking.dto;

import com.moviebooking.booking.entity.BookingStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor
public class BookingResponse {
    private Long id;
    private Long userId;
    private String userEmail;
    private Long showId;
    private String movieTitle;
    private String theaterName;
    private Integer screenNo;
    private String language;
    private String format;
    private LocalDateTime showTime;
    private List<String> seats;
    private BigDecimal totalAmount;
    private BookingStatus bookingStatus;
    private LocalDateTime bookingDate;
    private LocalDateTime lockExpiresAt;
    private String paymentMethod;
    private String transactionId;
    private long lockSecondsLeft;       // seconds until the seat hold expires (0 unless PENDING) - computed on the server
}
