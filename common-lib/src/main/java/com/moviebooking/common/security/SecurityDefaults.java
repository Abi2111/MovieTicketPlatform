package com.moviebooking.common.security;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/** Shared stateless JWT security setup; each service adds its own authorization rules. */
public final class SecurityDefaults {
    private SecurityDefaults() {}

    public static final String[] OPEN = {"/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**",
            "/actuator/**", "/h2-console/**", "/error"};

    public static HttpSecurity base(HttpSecurity http, JwtAuthenticationFilter jwt,
                                    RestAuthenticationEntryPoint entryPoint, RestAccessDeniedHandler deniedHandler) throws Exception {
        return http.csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .headers(h -> h.frameOptions(f -> f.sameOrigin()))
                .exceptionHandling(e -> e.authenticationEntryPoint(entryPoint).accessDeniedHandler(deniedHandler))
                .addFilterBefore(jwt, UsernamePasswordAuthenticationFilter.class);
    }
}
