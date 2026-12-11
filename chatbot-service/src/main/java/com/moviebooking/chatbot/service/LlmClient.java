package com.moviebooking.chatbot.service;

import com.fasterxml.jackson.databind.JsonNode;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Minimal client for ANY OpenAI-compatible chat-completions API (Groq, Google Gemini, OpenRouter, Ollama, ...).
 * Free options are selected purely through environment variables - see README.
 */
@Component
@Slf4j
public class LlmClient {
    private final RestClient rest;
    private final String provider;
    private final String model;
    private final String apiKey;
    private final double temperature;
    private final int maxTokens;
    private volatile String lastError;

    public LlmClient(@Value("${chatbot.llm.base-url}") String baseUrl,
                     @Value("${chatbot.llm.api-key:}") String apiKey,
                     @Value("${chatbot.llm.provider:custom}") String provider,
                     @Value("${chatbot.llm.model}") String model,
                     @Value("${chatbot.llm.temperature:0.5}") double temperature,
                     @Value("${chatbot.llm.max-tokens:1000}") int maxTokens,
                     @Value("${chatbot.llm.timeout-seconds:25}") int timeoutSeconds) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5_000);
        factory.setReadTimeout(timeoutSeconds * 1_000);
        this.rest = RestClient.builder().baseUrl(baseUrl.replaceAll("/+$", "")).requestFactory(factory).build();
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.provider = provider;
        this.model = model;
        this.temperature = temperature;
        this.maxTokens = maxTokens;
    }

    public boolean isConfigured() { return !apiKey.isBlank(); }
    public String provider() { return provider; }
    public String model() { return model; }

    /** @return the assistant's text, or empty when no key is set / the provider failed (caller falls back to rules). */
    @CircuitBreaker(name = "llm", fallbackMethod = "fallback")
    public Optional<String> complete(List<Map<String, String>> messages) {
        if (!isConfigured()) return Optional.empty();
        Optional<String> result = call(messages);
        lastError = null;
        return result;
    }

    /** Direct call WITHOUT circuit breaker/fallback so the admin self-test shows the provider's real error. */
    public String test() {
        if (!isConfigured()) return "LLM_API_KEY is not set";
        return call(List.of(Map.of("role", "user", "content", "Reply with the single word: OK"))).orElse("(provider returned an empty answer)");
    }

    public String lastError() { return lastError; }

    private Optional<String> call(List<Map<String, String>> messages) {
        Map<String, Object> body = Map.of("model", model, "messages", messages, "temperature", temperature, "max_tokens", maxTokens);
        JsonNode res = rest.post().uri("/chat/completions")
                .header("Authorization", "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body).retrieve().body(JsonNode.class);
        String text = res == null ? "" : res.path("choices").path(0).path("message").path("content").asText("");
        text = text.replaceAll("(?s)<think>.*?</think>", "").trim();        // some open models print their reasoning
        return text.isBlank() ? Optional.empty() : Optional.of(text);
    }

    public Optional<String> fallback(List<Map<String, String>> messages, Throwable t) {
        lastError = (t.getClass().getSimpleName() + ": " + String.valueOf(t.getMessage())).replaceAll("\\s+", " ");
        if (lastError.length() > 300) lastError = lastError.substring(0, 300);
        log.warn("LLM call failed ({} / {}): {} -> using rule-based answer", provider, model, lastError);
        return Optional.empty();
    }
}
