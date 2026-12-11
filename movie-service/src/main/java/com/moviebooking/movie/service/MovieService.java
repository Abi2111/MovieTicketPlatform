package com.moviebooking.movie.service;

import com.moviebooking.common.dto.PageResponse;
import com.moviebooking.common.exception.ResourceNotFoundException;
import com.moviebooking.movie.dto.MovieRequest;
import com.moviebooking.movie.dto.MovieResponse;
import com.moviebooking.movie.entity.Movie;
import com.moviebooking.movie.mapper.MovieMapper;
import com.moviebooking.movie.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class MovieService {
    private final MovieRepository repository;
    private final MovieMapper mapper;

    @Transactional(readOnly = true)
    public PageResponse<MovieResponse> search(String search, String genre, String language, String format, List<Long> ids, Pageable pageable) {
        Specification<Movie> spec = (root, q, cb) -> cb.conjunction();
        if (StringUtils.hasText(search))
            spec = spec.and((r, q, cb) -> cb.like(cb.lower(r.get("title")), "%" + search.trim().toLowerCase() + "%"));
        if (StringUtils.hasText(genre))
            spec = spec.and((r, q, cb) -> cb.equal(cb.lower(r.get("genre")), genre.trim().toLowerCase()));
        if (StringUtils.hasText(language))
            spec = spec.and((r, q, cb) -> cb.like(cb.lower(r.get("languages")), "%" + language.trim().toLowerCase() + "%"));
        if (StringUtils.hasText(format))
            spec = spec.and((r, q, cb) -> cb.like(cb.lower(r.get("formats")), "%" + format.trim().toLowerCase() + "%"));
        if (ids != null && !ids.isEmpty())
            spec = spec.and((r, q, cb) -> r.get("id").in(ids));
        return PageResponse.of(repository.findAll(spec, pageable), mapper::toResponse);
    }

    @Transactional(readOnly = true)
    public MovieResponse get(Long id) { return mapper.toResponse(find(id)); }

    @Transactional
    public MovieResponse create(MovieRequest request) {
        Movie saved = repository.save(mapper.toEntity(request));
        log.info("Movie created id={} title={}", saved.getId(), saved.getTitle());
        return mapper.toResponse(saved);
    }

    @Transactional
    public MovieResponse update(Long id, MovieRequest request) {
        Movie movie = find(id);
        mapper.update(request, movie);
        return mapper.toResponse(repository.save(movie));
    }

    @Transactional
    public void delete(Long id) { repository.delete(find(id)); }

    public List<String> genres() { return repository.findGenres(); }
    public List<String> languages() { return distinctCsv(repository.findAllLanguageCsv()); }
    public List<String> formats() { return distinctCsv(repository.findAllFormatCsv()); }

    private static List<String> distinctCsv(List<String> rows) {
        return rows.stream().filter(StringUtils::hasText).flatMap(r -> java.util.Arrays.stream(r.split(",")))
                .map(String::trim).filter(x -> !x.isEmpty()).distinct().sorted().toList();
    }

    private Movie find(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Movie not found with id " + id));
    }
}
