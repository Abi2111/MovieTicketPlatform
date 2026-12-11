package com.moviebooking.chatbot.client;

import com.moviebooking.chatbot.dto.ShowDto;
import com.moviebooking.common.dto.ApiResponse;
import com.moviebooking.common.dto.PageResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "show-service")
public interface ShowClient {
    @GetMapping("/shows")
    ApiResponse<PageResponse<ShowDto>> list(@RequestParam("city") String city, @RequestParam("date") String date, @RequestParam("size") int size);
}
