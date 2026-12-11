package com.moviebooking.booking.controller;

import com.moviebooking.booking.dto.BookingDtos.*;
import com.moviebooking.booking.dto.BookingResponse;
import com.moviebooking.booking.service.BookingService;
import com.moviebooking.common.dto.ApiResponse;
import com.moviebooking.common.dto.PageResponse;
import com.moviebooking.common.security.AuthUser;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
@Tag(name = "Bookings")
public class BookingController {
    private final BookingService service;

    @GetMapping("/shows/{showId}/seats")
    public ApiResponse<SeatMapResponse> seatMap(@PathVariable Long showId) {
        return ApiResponse.ok("Seat map fetched", service.seatMap(showId));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<BookingResponse>> create(@AuthenticationPrincipal AuthUser user,
                                                               @Valid @RequestBody CreateBookingRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Seats locked for 5 minutes. Complete payment to confirm.", service.createBooking(user, req)));
    }

    @PostMapping("/{id}/confirm")
    public ApiResponse<BookingResponse> confirm(@AuthenticationPrincipal AuthUser user, @PathVariable Long id,
                                                @Valid @RequestBody PaymentRequest payment) {
        return ApiResponse.ok("Booking confirmed", service.confirm(user, id, payment));
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<BookingResponse> cancel(@AuthenticationPrincipal AuthUser user, @PathVariable Long id) {
        return ApiResponse.ok("Booking cancelled", service.cancel(user, id));
    }

    @GetMapping("/my")
    public ApiResponse<PageResponse<BookingResponse>> my(@AuthenticationPrincipal AuthUser user,
            @PageableDefault(size = 10, sort = "bookingDate", direction = Sort.Direction.DESC) Pageable pageable) {
        return ApiResponse.ok("Booking history fetched", service.myBookings(user, pageable));
    }

    @GetMapping("/upcoming")
    public ApiResponse<java.util.List<BookingResponse>> upcoming(@AuthenticationPrincipal AuthUser user,
                                                                 @RequestParam(defaultValue = "48") int hours) {
        return ApiResponse.ok("Upcoming bookings fetched", service.upcoming(user, hours));
    }

    @GetMapping("/{id}")
    public ApiResponse<BookingResponse> get(@AuthenticationPrincipal AuthUser user, @PathVariable Long id) {
        return ApiResponse.ok("Booking fetched", service.get(user, id));
    }

    @GetMapping("/admin/all")
    public ApiResponse<PageResponse<BookingResponse>> all(
            @PageableDefault(size = 20, sort = "bookingDate", direction = Sort.Direction.DESC) Pageable pageable) {
        return ApiResponse.ok("All bookings fetched", service.allBookings(pageable));
    }
}
