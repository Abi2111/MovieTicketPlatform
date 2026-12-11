package com.moviebooking.auth;

import com.moviebooking.auth.dto.AuthDtos.AuthResponse;
import com.moviebooking.auth.dto.AuthDtos.RegisterRequest;
import com.moviebooking.auth.entity.Role;
import com.moviebooking.auth.repository.RefreshTokenRepository;
import com.moviebooking.auth.repository.RoleRepository;
import com.moviebooking.auth.repository.UserRepository;
import com.moviebooking.auth.service.AuthService;
import com.moviebooking.common.exception.ConflictException;
import com.moviebooking.common.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock UserRepository users;
    @Mock RoleRepository roles;
    @Mock RefreshTokenRepository refreshTokens;
    @Mock PasswordEncoder encoder;
    @Mock AuthenticationManager authManager;
    @Mock JwtUtil jwt;
    @InjectMocks AuthService service;

    private final RegisterRequest request = new RegisterRequest("Ravi", "ravi@test.com", "9876543210", "secret1");

    @Test
    void register_duplicateEmail_throwsConflict() {
        when(users.existsByEmailIgnoreCase("ravi@test.com")).thenReturn(true);
        assertThrows(ConflictException.class, () -> service.register(request));
        verify(users, never()).save(any());
    }

    @Test
    void register_success_returnsTokensAndUserRole() {
        when(users.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        when(roles.findByRoleName("ROLE_USER")).thenReturn(Optional.of(new Role("ROLE_USER")));
        when(encoder.encode("secret1")).thenReturn("hashed");
        when(jwt.generateAccessToken(any())).thenReturn("access-token");
        when(jwt.getAccessExpirationMs()).thenReturn(3600000L);

        AuthResponse response = service.register(request);

        assertEquals("access-token", response.accessToken());
        assertNotNull(response.refreshToken());
        assertEquals("ROLE_USER", response.user().role());
        verify(users).save(any());
    }
}
