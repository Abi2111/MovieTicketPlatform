package com.moviebooking.notification.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class NotificationRequest {
    @NotBlank @Email private String to;
    @NotBlank private String type;
    @NotBlank private String subject;
    @NotBlank private String body;
}
