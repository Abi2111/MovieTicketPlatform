package com.moviebooking.auth.service;

import com.moviebooking.auth.dto.AuthDtos.*;
import com.moviebooking.auth.entity.RefreshToken;
import com.moviebooking.auth.entity.Role;
import com.moviebooking.auth.entity.User;
import com.moviebooking.auth.repository.RefreshTokenRepository;
import com.moviebooking.auth.repository.RoleRepository;
import com.moviebooking.auth.repository.UserRepository;
import com.moviebooking.common.exception.BadRequestException;
import com.moviebooking.common.exception.ConflictException;
import com.moviebooking.common.exception.ResourceNotFoundException;
import com.moviebooking.common.security.AuthUser;
import com.moviebooking.common.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final JwtUtil jwt;

    @Value("${app.jwt.refresh-expiration-ms:604800000}")
    private long refreshExpirationMs;

    @Transactional
    public AuthResponse register(RegisterRequest r) {
        if (users.existsByEmailIgnoreCase(r.email())) throw new ConflictException("Email already registered");
        Role role = roles.findByRoleName("ROLE_USER").orElseThrow(() -> new IllegalStateException("ROLE_USER missing"));
        User u = new User();
        u.setName(r.name());
        u.setEmail(r.email().toLowerCase());
        u.setPhone(r.phone());
        u.setPassword(encoder.encode(r.password()));
        u.setRole(role);
        users.save(u);
        log.info("Registered user {}", u.getEmail());
        return issueTokens(u);
    }

    @Transactional
    public AuthResponse login(LoginRequest r) {
        authManager.authenticate(new UsernamePasswordAuthenticationToken(r.email(), r.password()));
        User u = users.findByEmailIgnoreCase(r.email()).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return issueTokens(u);
    }

    @Transactional
    public AuthResponse refresh(RefreshRequest r) {
        RefreshToken t = refreshTokens.findByToken(r.refreshToken())
                .orElseThrow(() -> new BadRequestException("Invalid refresh token"));
        if (t.getExpiryDate().isBefore(Instant.now())) {
            refreshTokens.delete(t);
            throw new BadRequestException("Refresh token expired, please login again");
        }
        return issueTokens(t.getUser());
    }

    public UserResponse me(AuthUser principal) {
        User u = users.findByEmailIgnoreCase(principal.email()).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return toResponse(u);
    }

    private AuthResponse issueTokens(User u) {
        refreshTokens.deleteByUser(u);
        refreshTokens.flush();
        RefreshToken rt = new RefreshToken();
        rt.setUser(u);
        rt.setToken(UUID.randomUUID().toString());
        rt.setExpiryDate(Instant.now().plusMillis(refreshExpirationMs));
        refreshTokens.save(rt);
        String access = jwt.generateAccessToken(new AuthUser(u.getId(), u.getEmail(), u.getName(), List.of(u.getRole().getRoleName())));
        return new AuthResponse(access, rt.getToken(), "Bearer", jwt.getAccessExpirationMs(), toResponse(u));
    }

    private UserResponse toResponse(User u) {
        return new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getPhone(), u.getRole().getRoleName());
    }
}
