package com.moviebooking.chatbot.config;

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
                        .requestMatchers(HttpMethod.POST, "/chatbot/chat").permitAll()     // guests can chat (no personal data)
                        .requestMatchers(HttpMethod.GET, "/chatbot/status").permitAll()
                        .anyRequest().authenticated());                                    // reminders need a logged-in user
        return http.build();
    }
}
