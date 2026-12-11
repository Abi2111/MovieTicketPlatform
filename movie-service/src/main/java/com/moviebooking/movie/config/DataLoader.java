package com.moviebooking.movie.config;

import com.moviebooking.movie.entity.Movie;
import com.moviebooking.movie.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * Seed data (IDs 1..8 in this order). show-service seeds shows for these IDs using the SAME language/format lists
 * (keep them in sync if you change them). Poster files live in frontend/src/assets/posters.
 */
@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {
    private final MovieRepository repository;

    @Override
    public void run(String... args) {
        if (repository.count() > 0) return;
        repository.saveAll(List.of(
                m("Pushpa 2", "Action", 200, 8.4, LocalDate.of(2024, 12, 5), "pushpa-2.svg", "Telugu,Hindi,Tamil", "2D,3D,IMAX",
                        "A rugged smuggler fights to protect his empire and his name as rivals close in from every side."),
                m("Kalki 2898 AD", "Sci-Fi", 181, 8.1, LocalDate.of(2024, 6, 27), "kalki-2898-ad.svg", "Telugu,Hindi,Tamil,English", "2D,3D,IMAX,4DX",
                        "In a far-future city ruled by a tyrant, an ancient prophecy sets a lone warrior on a path to save the world."),
                m("Devara", "Action", 176, 7.6, LocalDate.of(2024, 9, 27), "devara.svg", "Telugu,Hindi", "2D,3D",
                        "A fearless coastal leader is torn between loyalty to his people and the dark secrets of the sea."),
                m("Salaar", "Action", 175, 7.9, LocalDate.of(2023, 12, 22), "salaar.svg", "Telugu,Hindi,Tamil", "2D,IMAX",
                        "Two old friends become bitter rivals in a violent city where power is won with blood."),
                m("HIT 3", "Thriller", 155, 7.8, LocalDate.of(2025, 5, 1), "hit-3.svg", "Telugu,Hindi", "2D",
                        "A relentless investigator hunts a ruthless killer through a trail of chilling clues."),
                m("Tandel", "Romance", 150, 7.4, LocalDate.of(2025, 2, 7), "tandel.svg", "Telugu,Tamil", "2D",
                        "A fisherman's love story is tested by the sea, distance and borders."),
                m("OG", "Action", 155, 8.0, LocalDate.of(2025, 9, 25), "og.svg", "Telugu,Hindi", "2D,3D,IMAX",
                        "A former underworld legend returns to a port city to settle one last score."),
                m("Kingdom", "Action", 150, 7.7, LocalDate.of(2025, 7, 31), "kingdom.svg", "Telugu,Tamil,Hindi", "2D,3D",
                        "A soldier on a secret mission is pulled into a brutal battle for a hidden kingdom.")));
    }

    private Movie m(String title, String genre, int duration, double rating, LocalDate release, String poster,
                    String languages, String formats, String desc) {
        Movie m = new Movie();
        m.setTitle(title); m.setLanguage("Telugu"); m.setGenre(genre); m.setDuration(duration);
        m.setRating(rating); m.setReleaseDate(release); m.setPosterUrl(poster); m.setDescription(desc);
        m.setLanguages(languages); m.setFormats(formats);
        return m;
    }
}
