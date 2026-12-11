package com.moviebooking.show.client;

import com.moviebooking.common.dto.ApiResponse;
import com.moviebooking.show.dto.MovieDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "movie-service")
public interface MovieClient {
    @GetMapping("/movies/{id}")
    ApiResponse<MovieDto> getMovie(@PathVariable("id") Long id);
}
