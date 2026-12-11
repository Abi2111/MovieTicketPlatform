package com.moviebooking.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/** In-memory fixed-window rate limiter per client IP (no Redis needed). */
@Component
public class RateLimitFilter implements GlobalFilter, Ordered {
    private record Window(long start, AtomicInteger count) {}

    private final Map<String, Window> windows = new ConcurrentHashMap<>();
    private final int limit;
    private final long windowMs;

    public RateLimitFilter(@Value("${app.rate-limit.requests:300}") int limit,
                           @Value("${app.rate-limit.window-ms:10000}") long windowMs) {
        this.limit = limit;
        this.windowMs = windowMs;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String ip = exchange.getRequest().getRemoteAddress() == null ? "unknown"
                : exchange.getRequest().getRemoteAddress().getAddress().getHostAddress();
        long now = System.currentTimeMillis();
        Window w = windows.compute(ip, (k, v) -> {
            if (v == null || now - v.start() >= windowMs) return new Window(now, new AtomicInteger(1));
            v.count().incrementAndGet();
            return v;
        });
        if (w.count().get() > limit) {
            exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
            exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
            byte[] body = "{\"success\":false,\"message\":\"Too many requests, slow down\",\"data\":null}".getBytes(StandardCharsets.UTF_8);
            return exchange.getResponse().writeWith(Mono.just(exchange.getResponse().bufferFactory().wrap(body)));
        }
        return chain.filter(exchange);
    }

    @Override
    public int getOrder() { return -200; }
}
