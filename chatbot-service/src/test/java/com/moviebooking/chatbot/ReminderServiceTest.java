package com.moviebooking.chatbot;

import com.moviebooking.chatbot.dto.ChatDtos.ReminderDto;
import com.moviebooking.chatbot.service.ReminderService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.moviebooking.chatbot.ChatbotTestData.NOW;
import static com.moviebooking.chatbot.ChatbotTestData.booking;
import static org.junit.jupiter.api.Assertions.*;

class ReminderServiceTest {
    private final ReminderService service = new ReminderService();

    @Test
    void showInFortyFiveMinutes_isUrgent_andMentionsMovieTimeSeatsAndBookingId() {
        ReminderDto r = service.build(List.of(booking(NOW.plusMinutes(45))), NOW).get(0);
        assertEquals("URGENT", r.level());
        assertEquals(45, r.minutesLeft());
        assertEquals("5-URGENT", r.key());
        assertTrue(r.message().contains("Pushpa 2"));
        assertTrue(r.message().contains("4:00 PM"));
        assertTrue(r.message().contains("B8, B9"));
        assertTrue(r.message().contains("BK-5"));
    }

    @Test
    void laterToday_isToday_tomorrow_isUpcoming() {
        assertEquals("TODAY", service.build(List.of(booking(NOW.withHour(21).withMinute(0))), NOW).get(0).level());
        ReminderDto tomorrow = service.build(List.of(booking(NOW.plusDays(1).withHour(10))), NOW).get(0);
        assertEquals("UPCOMING", tomorrow.level());
        assertTrue(tomorrow.message().contains("tomorrow"));
    }

    @Test
    void showsThatAlreadyStartedLongAgo_areIgnored() {
        assertTrue(service.build(List.of(booking(NOW.minusHours(2))), NOW).isEmpty());
    }
}
