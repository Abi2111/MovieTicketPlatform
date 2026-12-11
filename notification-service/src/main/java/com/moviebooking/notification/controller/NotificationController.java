package com.moviebooking.notification.controller;

import com.moviebooking.common.dto.ApiResponse;
import com.moviebooking.common.dto.PageResponse;
import com.moviebooking.notification.dto.NotificationRequest;
import com.moviebooking.notification.entity.Notification;
import com.moviebooking.notification.service.NotificationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications")
public class NotificationController {
    private final NotificationService service;

    /** Internal endpoint called by booking-service (not exposed through the gateway). */
    @PostMapping("/send")
    public ResponseEntity<ApiResponse<Long>> send(@Valid @RequestBody NotificationRequest r) {
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(ApiResponse.ok("Notification queued", service.accept(r).getId()));
    }

    @GetMapping
    public ApiResponse<PageResponse<Notification>> list(
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return ApiResponse.ok("Notifications fetched", service.list(pageable));
    }
}
