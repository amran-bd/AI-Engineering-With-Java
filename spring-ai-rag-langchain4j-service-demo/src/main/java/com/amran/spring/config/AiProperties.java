package com.amran.spring.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.ai")
public record AiProperties(
        String baseUrl,
        String apiKey,
        String chatModel,
        String embeddingModel,
        double temperature,
        Rag rag,
        Cache cache) {

    public record Rag(int maxResults, double minScore, int chunkSize, int chunkOverlap) {}

    public record Cache(long maxSize, Duration ttl) {}
}
