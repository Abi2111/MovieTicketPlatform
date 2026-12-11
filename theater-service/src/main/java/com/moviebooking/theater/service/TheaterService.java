package com.moviebooking.theater.service;

import com.moviebooking.common.dto.PageResponse;
import com.moviebooking.common.exception.ResourceNotFoundException;
import com.moviebooking.theater.dto.TheaterRequest;
import com.moviebooking.theater.dto.TheaterResponse;
import com.moviebooking.theater.entity.Theater;
import com.moviebooking.theater.mapper.TheaterMapper;
import com.moviebooking.theater.repository.TheaterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TheaterService {
    private final TheaterRepository repository;
    private final TheaterMapper mapper;

    @Transactional(readOnly = true)
    public PageResponse<TheaterResponse> search(String search, String city, Pageable pageable) {
        Specification<Theater> spec = (r, q, cb) -> cb.conjunction();
        if (StringUtils.hasText(search))
            spec = spec.and((r, q, cb) -> cb.like(cb.lower(r.get("name")), "%" + search.trim().toLowerCase() + "%"));
        if (StringUtils.hasText(city))
            spec = spec.and((r, q, cb) -> cb.equal(cb.lower(r.get("city")), city.trim().toLowerCase()));
        return PageResponse.of(repository.findAll(spec, pageable), mapper::toResponse);
    }

    @Transactional(readOnly = true)
    public TheaterResponse get(Long id) { return mapper.toResponse(find(id)); }

    @Transactional
    public TheaterResponse create(TheaterRequest r) { return mapper.toResponse(repository.save(mapper.toEntity(r))); }

    @Transactional
    public TheaterResponse update(Long id, TheaterRequest r) {
        Theater t = find(id);
        mapper.update(r, t);
        return mapper.toResponse(repository.save(t));
    }

    @Transactional
    public void delete(Long id) { repository.delete(find(id)); }

    public List<String> cities() { return repository.findCities(); }

    private Theater find(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Theater not found with id " + id));
    }
}
