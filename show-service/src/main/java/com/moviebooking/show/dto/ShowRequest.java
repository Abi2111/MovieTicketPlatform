package com.moviebooking.show.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @NoArgsConstructor @AllArgsConstructor
public class ShowRequest {
    @NotNull private Long movieId;
    @NotNull private Long theaterId;
    @NotNull private LocalDateTime showTime;
    @NotNull @DecimalMin(value = "1.0", message = "Price must be positive") private BigDecimal price;
    @NotNull @Min(1) private Integer screenNo;
    @NotBlank(message = "Language is required") private String language;
    @NotBlank(message = "Format is required") private String format;
}
