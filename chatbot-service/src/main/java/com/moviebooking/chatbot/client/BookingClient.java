package com.moviebooking.chatbot.client;

import com.moviebooking.chatbot.dto.BookingDto;
import com.moviebooking.common.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "booking-service")
public interface BookingClient {
    /** Called with the END USER's own token, so the chatbot can only ever see that user's bookings. */
    @GetMapping("/bookings/upcoming")
    ApiResponse<List<BookingDto>> upcoming(@RequestHeader("Authorization") String authorization, @RequestParam("hours") int hours);
}
