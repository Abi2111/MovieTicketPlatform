package com.moviebooking.chatbot.controller;

import com.moviebooking.chatbot.dto.ChatDtos.*;
import com.moviebooking.chatbot.service.ChatService;
import com.moviebooking.common.dto.ApiResponse;
import com.moviebooking.common.security.AuthUser;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/chatbot")
@RequiredArgsConstructor
@Tag(name = "Chatbot (CineBuddy)")
public class ChatController {
    private final ChatService service;

    /** Guests may chat (movie suggestions only); with a token the bot also knows the user's own bookings. */
    @PostMapping("/chat")
    public ApiResponse<ChatResponse> chat(@AuthenticationPrincipal AuthUser user,
                                          @RequestHeader(value = "Authorization", required = false) String authorization,
                                          @Valid @RequestBody ChatRequest request) {
        return ApiResponse.ok("Reply generated", service.chat(user, authorization, request));
    }

    /** Proactive notifications: "You've booked X at 4 PM today ..." for the logged-in user. */
    @GetMapping("/reminders")
    public ApiResponse<List<ReminderDto>> reminders(@RequestHeader("Authorization") String authorization) {
        return ApiResponse.ok("Reminders fetched", service.reminders(authorization));
    }

    /** Admin only: calls the LLM once and returns its answer or the exact provider error (bad key, wrong model, blocked network ...). */
    @GetMapping("/llm-test")
    public ApiResponse<String> llmTest(@AuthenticationPrincipal AuthUser user) {
        if (user == null || !user.isAdmin()) throw new org.springframework.security.access.AccessDeniedException("Admin only");
        try {
            return ApiResponse.ok("LLM reachable", service.llmTest());
        } catch (Exception e) {
            return ApiResponse.fail("LLM call failed: " + e.getMessage(), null);
        }
    }

    @GetMapping("/status")
    public ApiResponse<StatusDto> status() { return ApiResponse.ok("Chatbot status", service.status()); }
}
