package com.moviebooking.theater.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class TheaterRequest {
    @NotBlank(message = "Name is required") private String name;
    @NotBlank(message = "City is required") private String city;
    @NotBlank(message = "Address is required") private String address;
    @NotNull @Min(value = 16, message = "At least 16 seats") @Max(value = 320, message = "At most 320 seats") private Integer totalSeats;
}
