package com.moviebooking.notification.entity;

import com.moviebooking.common.audit.Auditable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity @Table(name = "notifications")
@Getter @Setter @NoArgsConstructor
public class Notification extends Auditable {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String recipient;
    private String type;            // BOOKING_CONFIRMED | BOOKING_CANCELLED
    private String subject;
    @Column(length = 2000)
    private String body;
    private String status;          // QUEUED | SENT
    private LocalDateTime sentAt;
}
