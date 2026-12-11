package com.moviebooking.auth.dto;

import jakarta.validation.constraints.*;

public final class AuthDtos {
    private AuthDtos() {}

    public record RegisterRequest(
            @NotBlank(message = "Name is required") String name,
            @NotBlank(message = "Email is required") @Email(message = "Invalid email") String email,
            @Pattern(regexp = "^[0-9]{10}$", message = "Phone must be 10 digits") String phone,
            @NotBlank @Size(min = 6, message = "Password must be at least 6 characters") String password) {}

    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}

    public record RefreshRequest(@NotBlank String refreshToken) {}

    public record UserResponse(Long id, String name, String email, String phone, String role) {}

    public record AuthResponse(String accessToken, String refreshToken, String tokenType, long expiresInMs, UserResponse user) {}
}
