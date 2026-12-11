package com.moviebooking.booking.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** One row per locked/booked seat. The unique constraint is the last line of defence against double booking. */
@Entity
@Table(name = "seat_inventory", uniqueConstraints = @UniqueConstraint(columnNames = {"showId", "seatNumber"}))
@Getter @Setter @NoArgsConstructor
public class SeatInventory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private Long showId;
    @Column(nullable = false)
    private String seatNumber;
    private Long bookingId;
    @Enumerated(EnumType.STRING)
    private SeatStatus status;
    private LocalDateTime lockExpiresAt;

    public SeatInventory(Long showId, String seatNumber, Long bookingId, SeatStatus status, LocalDateTime lockExpiresAt) {
        this.showId = showId; this.seatNumber = seatNumber; this.bookingId = bookingId;
        this.status = status; this.lockExpiresAt = lockExpiresAt;
    }
}
