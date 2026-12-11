package com.moviebooking.theater.controller;

import com.moviebooking.common.dto.ApiResponse;
import com.moviebooking.common.dto.PageResponse;
import com.moviebooking.theater.dto.TheaterRequest;
import com.moviebooking.theater.dto.TheaterResponse;
import com.moviebooking.theater.service.TheaterService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/theaters")
@RequiredArgsConstructor
@Tag(name = "Theaters")
public class TheaterController {
    private final TheaterService service;

    @GetMapping
    public ApiResponse<PageResponse<TheaterResponse>> list(@RequestParam(required = false) String search,
                                                           @RequestParam(required = false) String city,
                                                           @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return ApiResponse.ok("Theaters fetched successfully", service.search(search, city, pageable));
    }

    @GetMapping("/{id}")
    public ApiResponse<TheaterResponse> get(@PathVariable Long id) {
        return ApiResponse.ok("Theater fetched successfully", service.get(id));
    }

    @GetMapping("/cities")
    public ApiResponse<List<String>> cities() { return ApiResponse.ok("Cities fetched", service.cities()); }

    @PostMapping
    public ResponseEntity<ApiResponse<TheaterResponse>> create(@Valid @RequestBody TheaterRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Theater created successfully", service.create(r)));
    }

    @PutMapping("/{id}")
    public ApiResponse<TheaterResponse> update(@PathVariable Long id, @Valid @RequestBody TheaterRequest r) {
        return ApiResponse.ok("Theater updated successfully", service.update(id, r));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResponse.ok("Theater deleted successfully", null);
    }
}
