package com.moviebooking.chatbot;

import com.moviebooking.chatbot.dto.ChatDtos.ChatResponse;
import com.moviebooking.chatbot.service.RuleBasedResponder;
import com.moviebooking.common.security.AuthUser;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.moviebooking.chatbot.ChatbotTestData.*;
import static org.junit.jupiter.api.Assertions.*;

class RuleBasedResponderTest {
    private final RuleBasedResponder responder = new RuleBasedResponder();
    private final AuthUser user = new AuthUser(2L, "user@movies.com", "Test User", List.of("ROLE_USER"));

    @Test
    void guestAskingAboutBookings_isAskedToSignIn() {
        ChatResponse r = responder.respond("when is my movie?", null, "Hyderabad", movies(), shows(), List.of(), NOW);
        assertEquals("RULES", r.source());
        assertTrue(r.reply().toLowerCase().contains("sign in"));
    }

    @Test
    void signedInUser_getsTheirBookingListed() {
        ChatResponse r = responder.respond("show my bookings", user, "Hyderabad", movies(), shows(), List.of(booking(NOW.plusMinutes(45))), NOW);
        assertTrue(r.reply().contains("Pushpa 2"));
        assertTrue(r.reply().contains("B8, B9"));
    }

    @Test
    void suggestion_prefersMoviesStillShowingToday_withBookButtons() {
        ChatResponse r = responder.respond("suggest an action movie for tonight", user, "Hyderabad", movies(), shows(), List.of(), NOW);
        assertFalse(r.actions().isEmpty());
        assertEquals("BOOK", r.actions().get(0).type());
        assertEquals(1L, r.actions().get(0).movieId());                 // highest rated action movie with an upcoming show
        assertFalse(r.reply().contains("Tandel"));                      // romance + no upcoming show
    }

    @Test
    void formatKeyword_filtersTheSuggestions() {
        ChatResponse r = responder.respond("any IMAX movie?", null, "Hyderabad", movies(), shows(), List.of(), NOW);
        assertEquals(1, r.actions().size());
        assertEquals(1L, r.actions().get(0).movieId());
    }
}
