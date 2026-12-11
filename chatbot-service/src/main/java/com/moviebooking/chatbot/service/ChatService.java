package com.moviebooking.chatbot.service;

import com.moviebooking.chatbot.dto.BookingDto;
import com.moviebooking.chatbot.client.DataGateway;
import com.moviebooking.chatbot.dto.ChatDtos.*;
import com.moviebooking.chatbot.dto.MovieDto;
import com.moviebooking.chatbot.dto.ShowDto;
import com.moviebooking.chatbot.entity.ChatLog;
import com.moviebooking.chatbot.repository.ChatLogRepository;
import com.moviebooking.common.security.AuthUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatService {
    private static final Pattern BOOK_TAG = Pattern.compile("\\[\\[\\s*BOOK\\s*:\\s*(\\d+)\\s*]]");
    private static final int MAX_HISTORY = 8;
    private static final int MAX_TURN_CHARS = 600;

    private final ContextService context;
    private final DataGateway data;
    private final PromptService prompts;
    private final LlmClient llm;
    private final RuleBasedResponder rules;
    private final ChatLogRepository logs;
    private final ReminderService reminders;

    @Value("${chatbot.default-city:Hyderabad}")
    private String defaultCity = "Hyderabad";

    /** Never throws: any internal problem degrades to the rule-based answer (and is logged with its stack trace). */
    public ChatResponse chat(AuthUser user, String authorization, ChatRequest req) {
        long started = System.currentTimeMillis();
        LocalDateTime now = LocalDateTime.now();
        String city = StringUtils.hasText(req.city()) ? req.city().trim() : defaultCity;
        ChatResponse response;
        try {
            response = answer(user, authorization, req, city, now);
        } catch (Exception e) {
            log.error("Chat failed - falling back to the rule-based answer", e);
            response = rules.respond(req.message(), user, city, List.of(), List.of(), List.of(), now);
        }
        save(user, req.message(), response, System.currentTimeMillis() - started);
        return response;
    }

    private ChatResponse answer(AuthUser user, String authorization, ChatRequest req, String city, LocalDateTime now) {
        List<MovieDto> movies = context.movies();
        List<ShowDto> shows = context.todayShows(city);
        List<BookingDto> bookings = user == null || authorization == null ? List.of() : data.upcomingBookings(authorization, 72);

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(msg("system", prompts.build(user == null ? null : user.name(), city, movies, shows, bookings, now)));
        history(req.history()).forEach(messages::add);
        messages.add(msg("user", truncate(req.message())));

        Optional<String> ai = llm.complete(messages);
        return ai.map(text -> parse(text, movies))
                .orElseGet(() -> rules.respond(req.message(), user, city, movies, shows, bookings, now));
    }

    /** Admin self-test: returns the provider's answer or throws its real error. */
    public String llmTest() { return llm.test(); }

    public List<ReminderDto> reminders(String authorization) {
        return reminders.build(data.upcomingBookings(authorization, 24), LocalDateTime.now());
    }

    public StatusDto status() {
        return new StatusDto(llm.isConfigured(), llm.provider(), llm.model(), llm.isConfigured() ? "AI" : "RULES", llm.lastError());
    }

    /** Extracts [[BOOK:id]] tags into action buttons and removes them from the visible text. */
    ChatResponse parse(String text, List<MovieDto> movies) {
        Map<Long, String> titles = new HashMap<>();
        movies.forEach(m -> titles.put(m.getId(), m.getTitle()));
        List<Action> actions = new ArrayList<>();
        Matcher m = BOOK_TAG.matcher(text);
        while (m.find() && actions.size() < 3) {
            long id = Long.parseLong(m.group(1));
            if (titles.containsKey(id) && actions.stream().noneMatch(a -> a.movieId() == id))
                actions.add(new Action("BOOK", "Book " + titles.get(id), id));
        }
        String clean = BOOK_TAG.matcher(text).replaceAll("").replaceAll("\\n{3,}", "\n\n").trim();
        return new ChatResponse(clean, actions, "AI");
    }

    private List<Map<String, String>> history(List<Turn> turns) {
        if (turns == null) return List.of();
        List<Turn> tail = turns.size() > MAX_HISTORY ? turns.subList(turns.size() - MAX_HISTORY, turns.size()) : turns;
        List<Map<String, String>> out = new ArrayList<>();
        for (Turn t : tail) {                                     // only user/assistant roles: a client can never inject a "system" turn
            if (t == null || !StringUtils.hasText(t.content())) continue;
            String role = "assistant".equalsIgnoreCase(t.role()) ? "assistant" : "user";
            out.add(msg(role, truncate(t.content())));
        }
        return out;
    }

    private void save(AuthUser user, String question, ChatResponse r, long ms) {
        try {
            ChatLog l = new ChatLog();
            l.setUserEmail(user == null ? "guest" : user.email());
            l.setQuestion(truncate(question));
            l.setAnswer(r.reply().length() > 3900 ? r.reply().substring(0, 3900) : r.reply());
            l.setSource(r.source());
            l.setLatencyMs(ms);
            logs.save(l);
        } catch (Exception e) { log.debug("chat log not saved: {}", e.toString()); }
    }

    private static String truncate(String s) { return s == null ? "" : s.length() > MAX_TURN_CHARS ? s.substring(0, MAX_TURN_CHARS) : s; }
    private static Map<String, String> msg(String role, String content) { return Map.of("role", role, "content", content); }
}
