package com.moviebooking.show.client;

import com.moviebooking.common.dto.ApiResponse;
import com.moviebooking.show.dto.TheaterDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "theater-service")
public interface TheaterClient {
    @GetMapping("/theaters/{id}")
    ApiResponse<TheaterDto> getTheater(@PathVariable("id") Long id);
}
