package com.moviebooking.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

@Component
public class JwtUtil {
    private final SecretKey key;
    private final long accessExpirationMs;

    public JwtUtil(@Value("${app.jwt.secret}") String secret,
                   @Value("${app.jwt.access-expiration-ms:3600000}") long accessExpirationMs) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessExpirationMs = accessExpirationMs;
    }

    public String generateAccessToken(AuthUser u) {
        Date now = new Date();
        return Jwts.builder().subject(u.email())
                .claim("uid", u.id()).claim("name", u.name()).claim("roles", u.roles())
                .issuedAt(now).expiration(new Date(now.getTime() + accessExpirationMs))
                .signWith(key).compact();
    }

    /** @throws io.jsonwebtoken.JwtException if invalid or expired */
    @SuppressWarnings("unchecked")
    public AuthUser parse(String token) {
        Claims c = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        return new AuthUser(((Number) c.get("uid")).longValue(), c.getSubject(), (String) c.get("name"),
                (List<String>) c.get("roles", List.class));
    }

    public long getAccessExpirationMs() { return accessExpirationMs; }
}
