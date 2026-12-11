package com.moviebooking.chatbot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

public final class ChatDtos {
    private ChatDtos() {}

    public record Turn(String role, String content) {}

    public record ChatRequest(@NotBlank(message = "message is required") @Size(max = 1000, message = "message too long") String message,
                              List<Turn> history, String city) {}

    /** type = BOOK -> the UI renders a "Book <movie>" button that opens that movie's showtimes. */
    public record Action(String type, String label, Long movieId) {}

    /** source = AI (LLM answered) | RULES (rule-based fallback). */
    public record ChatResponse(String reply, List<Action> actions, String source) {}

    /** level = URGENT (<=2h) | TODAY | UPCOMING; key changes when level changes so the UI re-notifies. */
    public record ReminderDto(Long bookingId, String key, String level, String movieTitle, String theaterName,
                              LocalDateTime showTime, long minutesLeft, String message) {}

    public record StatusDto(boolean aiEnabled, String provider, String model, String mode, String lastError) {}
}
