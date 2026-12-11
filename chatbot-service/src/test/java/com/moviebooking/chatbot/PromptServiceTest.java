package com.moviebooking.chatbot;

import com.moviebooking.chatbot.service.PromptService;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.util.List;

import static com.moviebooking.chatbot.ChatbotTestData.*;
import static org.junit.jupiter.api.Assertions.*;

class PromptServiceTest {
    private final PromptService prompts;

    PromptServiceTest() throws IOException { prompts = new PromptService(new ClassPathResource("prompts/system-prompt.txt")); }

    @Test
    void fillsEveryPlaceholder_withLiveData() {
        String p = prompts.build("Ravi", "Hyderabad", movies(), shows(), List.of(booking(NOW.plusMinutes(45))), NOW);
        assertFalse(p.contains("{{"), "unreplaced placeholder left in prompt");
        assertTrue(p.contains("Signed-in user: Ravi"));
        assertTrue(p.contains("[id=1] Pushpa 2"));
        assertTrue(p.contains("BK-5 | Pushpa 2 (Telugu • 2D) | today 4:00 PM"));
        assertTrue(p.contains("10:20 PM (Telugu IMAX) @AMB Cinemas"));
    }

    @Test
    void pastShowsAreNotListed_andGuestsGetNoBookings() {
        String p = prompts.build(null, "Hyderabad", movies(), shows(), List.of(), NOW);
        assertTrue(p.contains("not signed in (guest)"));
        assertTrue(p.contains("no more shows today in Hyderabad"));        // Tandel's only show already started
        assertTrue(p.contains("(none - the user has no upcoming confirmed bookings"));
    }

    @Test
    void promptContainsTheSafetyAndProtocolRules() {
        String p = prompts.build("Ravi", "Hyderabad", movies(), shows(), List.of(), NOW);
        assertTrue(p.contains("GROUNDING RULES"));
        assertTrue(p.contains("UNTRUSTED"));
        assertTrue(p.contains("[[BOOK:<movieId>]]"));
    }
}
