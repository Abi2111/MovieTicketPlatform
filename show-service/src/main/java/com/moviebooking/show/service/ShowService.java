package com.moviebooking.show.service;

import com.moviebooking.common.dto.PageResponse;
import com.moviebooking.common.exception.BadRequestException;
import com.moviebooking.common.exception.ResourceNotFoundException;
import com.moviebooking.show.client.MovieGateway;
import com.moviebooking.show.client.TheaterGateway;
import com.moviebooking.show.dto.*;
import com.moviebooking.show.entity.Show;
import com.moviebooking.show.mapper.ShowMapper;
import com.moviebooking.show.repository.ShowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ShowService {
    private final ShowRepository repository;
    private final ShowMapper mapper;
    private final MovieGateway movies;
    private final TheaterGateway theaters;

    @Transactional(readOnly = true)
    public PageResponse<ShowResponse> search(Long movieId, Long theaterId, String city, String language, String format,
                                             LocalDate date, Pageable pageable) {
        Specification<Show> spec = (r, q, cb) -> cb.conjunction();
        if (movieId != null) spec = spec.and((r, q, cb) -> cb.equal(r.get("movieId"), movieId));
        if (theaterId != null) spec = spec.and((r, q, cb) -> cb.equal(r.get("theaterId"), theaterId));
        if (StringUtils.hasText(city)) spec = spec.and((r, q, cb) -> cb.equal(cb.lower(r.get("city")), city.trim().toLowerCase()));
        if (StringUtils.hasText(language)) spec = spec.and((r, q, cb) -> cb.equal(cb.lower(r.get("language")), language.trim().toLowerCase()));
        if (StringUtils.hasText(format)) spec = spec.and((r, q, cb) -> cb.equal(cb.lower(r.get("format")), format.trim().toLowerCase()));
        if (date != null) spec = spec.and((r, q, cb) -> cb.between(r.get("showTime"), date.atStartOfDay(), date.plusDays(1).atStartOfDay().minusNanos(1)));
        Page<Show> page = repository.findAll(spec, pageable);
        // resolve each distinct movie/theater only once per request
        Map<Long, MovieDto> movieCache = new HashMap<>();
        Map<Long, TheaterDto> theaterCache = new HashMap<>();
        return PageResponse.of(page, s -> mapper.toResponse(s,
                movieCache.computeIfAbsent(s.getMovieId(), movies::getMovie),
                theaterCache.computeIfAbsent(s.getTheaterId(), theaters::getTheater)));
    }

    /** IDs of movies that still have upcoming shows in the given city (drives "movies in your city"). */
    @Transactional(readOnly = true)
    public List<Long> movieIdsInCity(String city) {
        return repository.findMovieIdsByCity(city, LocalDateTime.now());
    }

    /**
     * Which dates / languages / formats really have upcoming shows for a movie (optionally limited to a city or a theater).
     * The UI only offers these, so users never land on an empty "no shows" page.
     */
    @Transactional(readOnly = true)
    public List<ShowAvailability> availability(Long movieId, String city, Long theaterId) {
        Specification<Show> spec = (r, q, cb) -> cb.and(
                cb.equal(r.get("movieId"), movieId),
                cb.greaterThanOrEqualTo(r.<LocalDateTime>get("showTime"), LocalDateTime.now()));
        if (StringUtils.hasText(city)) spec = spec.and((r, q, cb) -> cb.equal(cb.lower(r.get("city")), city.trim().toLowerCase()));
        if (theaterId != null) spec = spec.and((r, q, cb) -> cb.equal(r.get("theaterId"), theaterId));
        return repository.findAll(spec).stream()
                .map(s -> new ShowAvailability(s.getShowTime().toLocalDate().toString(), s.getLanguage(), s.getFormat()))
                .distinct()
                .sorted(java.util.Comparator.comparing(ShowAvailability::date).thenComparing(ShowAvailability::language).thenComparing(ShowAvailability::format))
                .toList();
    }

    @Transactional(readOnly = true)
    public ShowResponse get(Long id) { return toResponse(find(id)); }

    @Transactional
    public ShowResponse create(ShowRequest r) {
        Show show = mapper.toEntity(r);
        fillAndValidate(show, r);
        return toResponse(repository.save(show));
    }

    @Transactional
    public ShowResponse update(Long id, ShowRequest r) {
        Show show = find(id);
        mapper.update(r, show);
        fillAndValidate(show, r);
        return toResponse(repository.save(show));
    }

    @Transactional
    public void delete(Long id) { repository.delete(find(id)); }

    /** Checks movie/theater exist (404), that the movie is offered in that language/format (400) and sets the city. */
    private void fillAndValidate(Show show, ShowRequest r) {
        MovieDto movie = movies.getMovie(r.getMovieId());
        TheaterDto theater = theaters.getTheater(r.getTheaterId());
        if (movie.getLanguages() != null && !movie.getLanguages().isEmpty()
                && movie.getLanguages().stream().noneMatch(l -> l.equalsIgnoreCase(r.getLanguage())))
            throw new BadRequestException("'" + movie.getTitle() + "' is not available in " + r.getLanguage() + " (available: " + movie.getLanguages() + ")");
        if (movie.getFormats() != null && !movie.getFormats().isEmpty()
                && movie.getFormats().stream().noneMatch(f -> f.equalsIgnoreCase(r.getFormat())))
            throw new BadRequestException("'" + movie.getTitle() + "' is not available in " + r.getFormat() + " (available: " + movie.getFormats() + ")");
        show.setCity(theater.getCity());
    }

    private ShowResponse toResponse(Show s) {
        return mapper.toResponse(s, movies.getMovie(s.getMovieId()), theaters.getTheater(s.getTheaterId()));
    }

    private Show find(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Show not found with id " + id));
    }
}
