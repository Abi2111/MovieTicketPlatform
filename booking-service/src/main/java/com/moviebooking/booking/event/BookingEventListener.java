package com.moviebooking.booking.event;

import com.moviebooking.booking.client.NotificationGateway;
import com.moviebooking.booking.dto.BookingDtos.NotificationRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Reacts (asynchronously, after commit) to booking events by asking notification-service to send an e-mail. */
@Component
@RequiredArgsConstructor
public class BookingEventListener {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", Locale.ENGLISH);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);
    private final NotificationGateway notifications;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void on(BookingEvent e) {
        String details = "Movie   : " + e.movieTitle() + (e.variant() == null || e.variant().isBlank() ? "" : " (" + e.variant() + ")")
                + "\nTheater : " + e.theaterName() + "\nShow    : " + e.showTime().format(FMT)
                + "\nSeats   : " + e.seats() + "\nAmount  : Rs. " + e.amount();
        String type; String subject; String intro;
        switch (e.type()) {
            case CONFIRMED -> { type = "BOOKING_CONFIRMED"; subject = "Booking confirmed #" + e.bookingId() + " - " + e.movieTitle(); intro = "Your tickets are confirmed!"; }
            case CANCELLED -> { type = "BOOKING_CANCELLED"; subject = "Booking cancelled #" + e.bookingId() + " - " + e.movieTitle(); intro = "Your booking has been cancelled and the amount will be refunded."; }
            default -> { type = "BOOKING_REMINDER"; subject = "Reminder: " + e.movieTitle() + " starts at " + e.showTime().format(TIME);
                intro = "Your show starts soon - please arrive 20-30 minutes early and keep your booking ID BK-" + e.bookingId() + " handy."; }
        }
        String body = "Hi " + e.userName() + ",\n\n" + intro + "\n" + details + "\n\nThank you for booking with CineBook!";
        notifications.send(new NotificationRequest(e.email(), type, subject, body));
    }
}
