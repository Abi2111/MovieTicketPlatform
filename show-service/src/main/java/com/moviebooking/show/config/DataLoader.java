package com.moviebooking.show.config;

import com.moviebooking.show.entity.Show;
import com.moviebooking.show.repository.ShowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Seeds 7 days of shows for the 15 seeded theaters (IDs/cities must match theater-service's seed) and the 8 seeded
 * movies (IDs/languages/formats must match movie-service's seed).
 * 35 screens x 4 slots x 7 days = 980 shows. Each screen plays one movie per day, rotating daily, so every city
 * only has SOME movies on a given day (Mumbai/Vizag have fewer screens than Hyderabad).
 */
@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {
    public static final int TOTAL_SEEDED_SHOWS = 980;

    private static final LocalTime[] SLOTS = {LocalTime.of(11, 45), LocalTime.of(13, 20), LocalTime.of(16, 45), LocalTime.of(22, 20)};

    /** index = theaterId - 1 : {city, screens, basePrice} */
    private static final String[][] THEATERS = {
            {"Hyderabad", "3", "200"}, {"Hyderabad", "3", "350"}, {"Hyderabad", "3", "180"}, {"Hyderabad", "3", "250"}, {"Hyderabad", "3", "300"},
            {"Bengaluru", "2", "260"}, {"Bengaluru", "2", "230"}, {"Bengaluru", "2", "200"},
            {"Chennai", "2", "220"}, {"Chennai", "2", "200"}, {"Chennai", "2", "180"},
            {"Mumbai", "2", "380"}, {"Mumbai", "2", "420"},
            {"Visakhapatnam", "2", "180"}, {"Visakhapatnam", "2", "160"}};

    /** index = movieId - 1 */
    private static final String[][] LANGUAGES = {
            {"Telugu", "Hindi", "Tamil"}, {"Telugu", "Hindi", "Tamil", "English"}, {"Telugu", "Hindi"}, {"Telugu", "Hindi", "Tamil"},
            {"Telugu", "Hindi"}, {"Telugu", "Tamil"}, {"Telugu", "Hindi"}, {"Telugu", "Tamil", "Hindi"}};
    private static final String[][] FORMATS = {
            {"2D", "3D", "IMAX"}, {"2D", "3D", "IMAX", "4DX"}, {"2D", "3D"}, {"2D", "IMAX"},
            {"2D"}, {"2D"}, {"2D", "3D", "IMAX"}, {"2D", "3D"}};

    private final ShowRepository repository;

    private static int surcharge(String format) {
        return switch (format) { case "3D" -> 50; case "IMAX" -> 100; case "4DX" -> 150; default -> 0; };
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) return;
        List<Show> shows = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (int day = 0; day < 7; day++) {
            int screenIdx = 0;
            for (int t = 0; t < THEATERS.length; t++) {
                String city = THEATERS[t][0];
                int screens = Integer.parseInt(THEATERS[t][1]);
                int base = Integer.parseInt(THEATERS[t][2]);
                for (int screen = 1; screen <= screens; screen++, screenIdx++) {
                    int movieIdx = (screenIdx + day) % LANGUAGES.length;
                    List<String[]> combos = new ArrayList<>();           // language x format, primary language first
                    for (String lang : LANGUAGES[movieIdx]) for (String fmt : FORMATS[movieIdx]) combos.add(new String[]{lang, fmt});
                    for (int slot = 0; slot < SLOTS.length; slot++) {
                        String[] combo = slot == 0 ? combos.get(0) : combos.get((slot + screenIdx + day) % combos.size());
                        Show s = new Show();
                        s.setMovieId(movieIdx + 1L);
                        s.setTheaterId(t + 1L);
                        s.setCity(city);
                        s.setScreenNo(screen);
                        s.setLanguage(combo[0]);
                        s.setFormat(combo[1]);
                        s.setShowTime(today.plusDays(day).atTime(SLOTS[slot]));
                        s.setPrice(BigDecimal.valueOf(base + (screen - 1) * 20L + surcharge(combo[1])));
                        shows.add(s);
                    }
                }
            }
        }
        repository.saveAll(shows);
    }
}
