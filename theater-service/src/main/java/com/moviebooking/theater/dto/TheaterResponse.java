package com.moviebooking.theater.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class TheaterResponse {
    private Long id;
    private String name;
    private String city;
    private String address;
    private Integer totalSeats;
}
