package com.moviebooking.booking.client;

import com.moviebooking.booking.dto.BookingDtos.NotificationRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "notification-service")
public interface NotificationClient {
    @PostMapping("/notifications/send")
    void send(@RequestBody NotificationRequest request);
}
