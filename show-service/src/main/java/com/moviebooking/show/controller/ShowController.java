package com.moviebooking.show.controller;

import com.moviebooking.common.dto.ApiResponse;
import com.moviebooking.common.dto.PageResponse;
import com.moviebooking.show.dto.ShowAvailability;
import com.moviebooking.show.dto.ShowRequest;
import com.moviebooking.show.dto.ShowResponse;
import com.moviebooking.show.service.ShowService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/shows")
@RequiredArgsConstructor
@Tag(name = "Shows")
public class ShowController {
    private final ShowService service;

    @GetMapping
    public ApiResponse<PageResponse<ShowResponse>> list(
            @RequestParam(required = false) Long movieId,
            @RequestParam(required = false) Long theaterId,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) String format,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @PageableDefault(size = 100, sort = "showTime", direction = Sort.Direction.ASC) Pageable pageable) {
        return ApiResponse.ok("Shows fetched successfully", service.search(movieId, theaterId, city, language, format, date, pageable));
    }

    @GetMapping("/availability")
    public ApiResponse<List<ShowAvailability>> availability(@RequestParam Long movieId,
                                                            @RequestParam(required = false) String city,
                                                            @RequestParam(required = false) Long theaterId) {
        return ApiResponse.ok("Availability fetched", service.availability(movieId, city, theaterId));
    }

    @GetMapping("/movies")
    public ApiResponse<List<Long>> moviesInCity(@RequestParam String city) {
        return ApiResponse.ok("Movies available in " + city, service.movieIdsInCity(city));
    }

    @GetMapping("/{id}")
    public ApiResponse<ShowResponse> get(@PathVariable Long id) {
        return ApiResponse.ok("Show fetched successfully", service.get(id));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ShowResponse>> create(@Valid @RequestBody ShowRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Show created successfully", service.create(r)));
    }

    @PutMapping("/{id}")
    public ApiResponse<ShowResponse> update(@PathVariable Long id, @Valid @RequestBody ShowRequest r) {
        return ApiResponse.ok("Show updated successfully", service.update(id, r));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResponse.ok("Show deleted successfully", null);
    }
}
