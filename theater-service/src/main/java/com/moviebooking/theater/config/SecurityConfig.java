package com.moviebooking.theater.config;

import com.moviebooking.common.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {
    private final JwtAuthenticationFilter jwtFilter;
    private final RestAuthenticationEntryPoint entryPoint;
    private final RestAccessDeniedHandler deniedHandler;

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        SecurityDefaults.base(http, jwtFilter, entryPoint, deniedHandler)
                .authorizeHttpRequests(a -> a
                        .requestMatchers(SecurityDefaults.OPEN).permitAll()
                        .requestMatchers(HttpMethod.GET, "/theaters/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/theaters/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/theaters/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/theaters/**").hasRole("ADMIN")
                        .anyRequest().authenticated());
        return http.build();
    }
}
