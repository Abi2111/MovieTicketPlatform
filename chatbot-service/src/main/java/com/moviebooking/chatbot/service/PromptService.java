package com.moviebooking.chatbot.service;

import com.moviebooking.chatbot.dto.BookingDto;
import com.moviebooking.chatbot.dto.MovieDto;
import com.moviebooking.chatbot.dto.ShowDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/** Builds the system prompt: the static "training" text (prompts/system-prompt.txt) + live data of the user/city. */
@Service
public class PromptService {
    static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);
    private static final DateTimeFormatter NOW_FMT = DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy, h:mm a", Locale.ENGLISH);
    private static final DateTimeFormatter DAY_FMT = DateTimeFormatter.ofPattern("EEE dd MMM", Locale.ENGLISH);

    private final String template;

    public PromptService(@Value("classpath:prompts/system-prompt.txt") Resource resource) throws IOException {
        this.template = resource.getContentAsString(StandardCharsets.UTF_8);
    }

    public String build(String userName, String city, List<MovieDto> movies, List<ShowDto> shows,
                        List<BookingDto> bookings, LocalDateTime now) {
        return template
                .replace("{{NOW}}", now.format(NOW_FMT))
                .replace("{{USER}}", userName == null ? "not signed in (guest)" : clean(userName))
                .replace("{{CITY}}", clean(city))
                .replace("{{MOVIES}}", moviesBlock(movies, shows, city, now))
                .replace("{{BOOKINGS}}", bookingsBlock(bookings, now));
    }

    static String moviesBlock(List<MovieDto> movies, List<ShowDto> shows, String city, LocalDateTime now) {
        if (movies.isEmpty()) return "(movie catalogue is currently unavailable)";
        return movies.stream().map(m -> {
            String times = shows.stream()
                    .filter(s -> m.getId().equals(s.getMovieId()) && s.getShowTime().isAfter(now))
                    .sorted(Comparator.comparing(ShowDto::getShowTime)).limit(4)
                    .map(s -> s.getShowTime().format(TIME) + " (" + s.getLanguage() + " " + s.getFormat() + ") @" + s.getTheaterName() + " ₹" + s.getPrice().intValue())
                    .collect(Collectors.joining("; "));
            return "[id=" + m.getId() + "] " + m.getTitle() + " | " + m.getGenre() + " | languages: " + String.join("/", nz(m.getLanguages()))
                    + " | formats: " + String.join("/", nz(m.getFormats())) + " | " + runtime(m.getDuration()) + " | ★" + m.getRating()
                    + " | " + (times.isEmpty() ? "no more shows today in " + city : "next shows today: " + times);
        }).collect(Collectors.joining("\n"));
    }

    static String bookingsBlock(List<BookingDto> bookings, LocalDateTime now) {
        if (bookings == null || bookings.isEmpty()) return "(none - the user has no upcoming confirmed bookings, or is not signed in)";
        return bookings.stream().map(b -> "BK-" + b.getId() + " | " + b.getMovieTitle() + " (" + b.getLanguage() + " • " + b.getFormat() + ") | "
                + dayLabel(b.getShowTime(), now) + " " + b.getShowTime().format(TIME) + " (in " + humanLeft(Duration.between(now, b.getShowTime()).toMinutes()) + ") | "
                + b.getTheaterName() + ", Screen " + b.getScreenNo() + " | seats " + String.join(",", nz(b.getSeats())))
                .collect(Collectors.joining("\n"));
    }

    static String dayLabel(LocalDateTime t, LocalDateTime now) {
        LocalDate d = t.toLocalDate();
        if (d.equals(now.toLocalDate())) return "today";
        if (d.equals(now.toLocalDate().plusDays(1))) return "tomorrow";
        return d.format(DAY_FMT);
    }

    static String humanLeft(long minutes) {
        if (minutes < 60) return Math.max(minutes, 0) + " min";
        return (minutes / 60) + " h " + (minutes % 60) + " min";
    }

    private static String runtime(Integer m) { return m == null ? "" : (m / 60) + "h" + String.format("%02d", m % 60) + "m"; }
    private static <T> List<T> nz(List<T> l) { return l == null ? List.of() : l; }
    private static String clean(String s) { return s == null ? "" : s.replaceAll("[\\r\\n{}\\[\\]]", " ").trim(); }
}
