package com.moviebooking.booking.entity;

import com.moviebooking.common.audit.Auditable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name = "bookings")
@Getter @Setter @NoArgsConstructor
public class Booking extends Auditable {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private String userEmail;
    private String userName;
    private Long showId;
    private String movieTitle;       // snapshots so history survives changes in other services
    private String theaterName;
    private Integer screenNo;
    @Column(name = "show_language")
    private String language;
    @Column(name = "show_format")
    private String format;
    private LocalDateTime showTime;
    private String seatNumbers;      // "B8,B9,B10"
    private BigDecimal totalAmount;
    @Enumerated(EnumType.STRING)
    private BookingStatus bookingStatus;
    private LocalDateTime bookingDate;
    private LocalDateTime lockExpiresAt;
    private String paymentMethod;
    private String transactionId;
    private boolean reminderSent;      // true once the "your show starts soon" reminder has been sent
}
