package com.moviebooking.chatbot.service;

import com.moviebooking.chatbot.dto.BookingDto;
import com.moviebooking.chatbot.dto.ChatDtos.Action;
import com.moviebooking.chatbot.dto.ChatDtos.ChatResponse;
import com.moviebooking.chatbot.dto.MovieDto;
import com.moviebooking.chatbot.dto.ShowDto;
import com.moviebooking.common.security.AuthUser;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/** Keyword-based answers used when no LLM key is configured or the provider is down. Same data, simpler language. */
@Component
public class RuleBasedResponder {

    public ChatResponse respond(String message, AuthUser user, String city, List<MovieDto> movies, List<ShowDto> shows,
                                List<BookingDto> bookings, LocalDateTime now) {
        String q = message == null ? "" : message.toLowerCase(Locale.ROOT).trim();

        if (containsAny(q, "my booking", "my ticket", "my show", "booked", "upcoming", "remind", "when is my", "my movie")) {
            if (user == null) return reply("Please sign in to see your bookings and reminders. 🔐", List.of());
            if (bookings.isEmpty()) {
                ChatResponse s = suggest(q, city, movies, shows, now);
                return reply("You have no upcoming bookings right now.\n" + s.reply(), s.actions());
            }
            String text = bookings.stream().map(b -> "🎟️ BK-" + b.getId() + ": " + b.getMovieTitle() + " (" + b.getLanguage() + " • " + b.getFormat() + ") – "
                            + PromptService.dayLabel(b.getShowTime(), now) + " " + b.getShowTime().format(PromptService.TIME)
                            + " at " + b.getTheaterName() + ", Screen " + b.getScreenNo() + ", seats " + String.join(", ", b.getSeats()))
                    .collect(Collectors.joining("\n"));
            return reply("Here are your upcoming shows:\n" + text + "\nPlease reach the theatre 20–30 minutes early.", List.of());
        }
        if (q.matches("^(hi|hello|hey|hii|namaste|namaskaram|vanakkam|good (morning|afternoon|evening)).*")) {
            return reply("Hi" + (user == null ? "" : " " + user.name().split(" ")[0]) + "! I'm CineBuddy 🎬. I can remind you about your booked shows and suggest what to watch in " + city + ". What would you like?", List.of());
        }
        if (containsAny(q, "how to book", "how do i book", "how can i book", "steps")) {
            return reply("Booking is easy: pick your city → open a movie → choose language & format → choose theatre & time → select seats → pay within 5 minutes. Want a suggestion to start with?", List.of());
        }
        if (containsAny(q, "suggest", "recommend", "movie", "watch", "playing", "tonight", "today", "best", "book", "show", "action", "thriller", "romance", "sci", "3d", "imax", "4dx", "telugu", "hindi", "tamil", "english")) {
            return suggest(q, city, movies, shows, now);
        }
        return reply("I can remind you about your booked shows and suggest movies in " + city + ". Try asking: \"What's playing tonight?\" or \"When is my movie?\"", List.of());
    }

    private ChatResponse suggest(String q, String city, List<MovieDto> movies, List<ShowDto> shows, LocalDateTime now) {
        if (movies.isEmpty()) return reply("I can't load the movie list right now. Please try again in a moment.", List.of());
        List<MovieDto> pool = new ArrayList<>(movies);
        for (String g : List.of("action", "thriller", "romance", "sci-fi", "sci fi", "drama", "comedy"))
            if (q.contains(g)) { List<MovieDto> f = pool.stream().filter(m -> m.getGenre() != null && m.getGenre().toLowerCase().replace("-", " ").contains(g.replace("-", " "))).toList(); if (!f.isEmpty()) pool = new ArrayList<>(f); }
        for (String f : List.of("imax", "3d", "4dx"))
            if (q.contains(f)) { List<MovieDto> p = pool.stream().filter(m -> m.getFormats() != null && m.getFormats().stream().anyMatch(x -> x.equalsIgnoreCase(f))).toList(); if (!p.isEmpty()) pool = new ArrayList<>(p); }
        for (String l : List.of("telugu", "hindi", "tamil", "english"))
            if (q.contains(l)) { List<MovieDto> p = pool.stream().filter(m -> m.getLanguages() != null && m.getLanguages().stream().anyMatch(x -> x.equalsIgnoreCase(l))).toList(); if (!p.isEmpty()) pool = new ArrayList<>(p); }

        List<MovieDto> picks = pool.stream()
                .filter(m -> shows.stream().anyMatch(s -> m.getId().equals(s.getMovieId()) && s.getShowTime().isAfter(now)))
                .sorted(Comparator.comparing(MovieDto::getRating, Comparator.nullsLast(Comparator.reverseOrder()))).limit(3).toList();
        boolean today = !picks.isEmpty();
        if (!today) picks = pool.stream().sorted(Comparator.comparing(MovieDto::getRating, Comparator.nullsLast(Comparator.reverseOrder()))).limit(3).toList();

        List<Action> actions = new ArrayList<>();
        StringBuilder sb = new StringBuilder(today ? "🎬 Top picks in " + city + " today:\n" : "No more shows today in " + city + ", but these are top rated:\n");
        for (MovieDto m : picks) {
            String next = shows.stream().filter(s -> m.getId().equals(s.getMovieId()) && s.getShowTime().isAfter(now))
                    .min(Comparator.comparing(ShowDto::getShowTime))
                    .map(s -> " – next show " + s.getShowTime().format(PromptService.TIME) + " (" + s.getLanguage() + " " + s.getFormat() + ")").orElse("");
            sb.append("• ").append(m.getTitle()).append(" (★").append(m.getRating()).append(")").append(next).append("\n");
            actions.add(new Action("BOOK", "Book " + m.getTitle(), m.getId()));
        }
        return reply(sb.toString().trim(), actions);
    }

    private static boolean containsAny(String q, String... keys) {
        for (String k : keys) if (q.contains(k)) return true;
        return false;
    }

    private static ChatResponse reply(String text, List<Action> actions) { return new ChatResponse(text, actions, "RULES"); }
}
