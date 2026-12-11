package com.moviebooking.booking.client;

import com.moviebooking.booking.dto.ShowDto;
import com.moviebooking.common.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "show-service")
public interface ShowClient {
    @GetMapping("/shows/{id}")
    ApiResponse<ShowDto> getShow(@PathVariable("id") Long id);
}
