package com.moviebooking.chatbot.service;

import com.moviebooking.chatbot.dto.BookingDto;
import com.moviebooking.chatbot.dto.ChatDtos.ReminderDto;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/** Turns upcoming bookings into friendly in-app reminders ("You've booked X at 4:00 PM today ..."). */
@Service
public class ReminderService {

    public List<ReminderDto> build(List<BookingDto> bookings, LocalDateTime now) {
        if (bookings == null) return List.of();
        return bookings.stream()
                .filter(b -> b.getShowTime() != null && b.getShowTime().isAfter(now.minusMinutes(5)))
                .map(b -> toReminder(b, now)).toList();
    }

    ReminderDto toReminder(BookingDto b, LocalDateTime now) {
        long minutes = Math.max(0, Duration.between(now, b.getShowTime()).toMinutes());
        String level = minutes <= 120 ? "URGENT" : b.getShowTime().toLocalDate().equals(now.toLocalDate()) ? "TODAY" : "UPCOMING";
        String variant = (b.getLanguage() == null ? "" : b.getLanguage()) + (b.getFormat() == null ? "" : " • " + b.getFormat());
        String when = PromptService.dayLabel(b.getShowTime(), now) + " at " + b.getShowTime().format(PromptService.TIME);
        String where = b.getTheaterName() + ", Screen " + b.getScreenNo();
        String seats = b.getSeats() == null ? "" : ", seats " + String.join(", ", b.getSeats());
        String msg = switch (level) {
            case "URGENT" -> "⏰ Your show is starting soon! \"" + b.getMovieTitle() + "\" (" + variant + ") starts " + when + " at " + where + seats
                    + " – in " + PromptService.humanLeft(minutes) + ". Please arrive 20–30 minutes early and keep booking ID BK-" + b.getId() + " handy.";
            case "TODAY" -> "🎬 Reminder: you've booked \"" + b.getMovieTitle() + "\" (" + variant + ") " + when + " at " + where + seats + ".";
            default -> "📅 Coming up: \"" + b.getMovieTitle() + "\" (" + variant + ") " + when + " at " + where + seats + ".";
        };
        return new ReminderDto(b.getId(), b.getId() + "-" + level, level, b.getMovieTitle(), b.getTheaterName(), b.getShowTime(), minutes, msg);
    }
}
