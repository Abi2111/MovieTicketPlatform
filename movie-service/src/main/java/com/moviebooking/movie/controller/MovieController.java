package com.moviebooking.movie.controller;

import com.moviebooking.common.dto.ApiResponse;
import com.moviebooking.common.dto.PageResponse;
import com.moviebooking.movie.dto.MovieRequest;
import com.moviebooking.movie.dto.MovieResponse;
import com.moviebooking.movie.service.MovieService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/movies")
@RequiredArgsConstructor
@Tag(name = "Movies")
public class MovieController {
    private final MovieService service;

    @Operation(summary = "List movies with search, filter, sort (?sort=rating,desc) and pagination")
    @GetMapping
    public ApiResponse<PageResponse<MovieResponse>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) String format,
            @RequestParam(required = false) List<Long> ids,
            @PageableDefault(size = 12, sort = "releaseDate", direction = Sort.Direction.DESC) Pageable pageable) {
        return ApiResponse.ok("Movies fetched successfully", service.search(search, genre, language, format, ids, pageable));
    }

    @GetMapping("/{id}")
    public ApiResponse<MovieResponse> get(@PathVariable Long id) {
        return ApiResponse.ok("Movie fetched successfully", service.get(id));
    }

    @GetMapping("/genres")
    public ApiResponse<List<String>> genres() { return ApiResponse.ok("Genres fetched", service.genres()); }

    @GetMapping("/languages")
    public ApiResponse<List<String>> languages() { return ApiResponse.ok("Languages fetched", service.languages()); }

    @GetMapping("/formats")
    public ApiResponse<List<String>> formats() { return ApiResponse.ok("Formats fetched", service.formats()); }

    @PostMapping
    public ResponseEntity<ApiResponse<MovieResponse>> create(@Valid @RequestBody MovieRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Movie created successfully", service.create(request)));
    }

    @PutMapping("/{id}")
    public ApiResponse<MovieResponse> update(@PathVariable Long id, @Valid @RequestBody MovieRequest request) {
        return ApiResponse.ok("Movie updated successfully", service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResponse.ok("Movie deleted successfully", null);
    }
}
