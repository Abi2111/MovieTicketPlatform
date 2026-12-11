package com.moviebooking.chatbot.client;

import com.moviebooking.chatbot.dto.MovieDto;
import com.moviebooking.common.dto.ApiResponse;
import com.moviebooking.common.dto.PageResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "movie-service")
public interface MovieClient {
    @GetMapping("/movies")
    ApiResponse<PageResponse<MovieDto>> list(@RequestParam("size") int size, @RequestParam("sort") String sort);
}
