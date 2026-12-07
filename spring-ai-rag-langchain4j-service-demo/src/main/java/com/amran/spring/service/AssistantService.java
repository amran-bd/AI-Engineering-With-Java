package com.amran.spring.service;

import com.amran.spring.ai.EnterpriseAssistant;
import com.amran.spring.config.AiProperties;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Locale;

/**
 * Cost control from the article: repeated question -> cache -> no LLM call.
 * Caffeine's get(key, loader) is atomic, so N concurrent identical questions trigger ONE LLM call.
 * Failed calls throw and are not cached.
 */
@Service
public class AssistantService {

    private final EnterpriseAssistant assistant;
    private final Cache<String, String> cache;

    @Autowired
    public AssistantService(EnterpriseAssistant assistant, AiProperties props) {
        this(assistant, props.cache().maxSize(), props.cache().ttl());
    }

    public AssistantService(EnterpriseAssistant assistant, long maxSize, Duration ttl) {
        this.assistant = assistant;
        this.cache = Caffeine.newBuilder()
                .maximumSize(maxSize)
                .expireAfterWrite(ttl)
                .recordStats()
                .build();
    }

    public String ask(String question) {
        return cache.get(normalize(question), key -> assistant.answer(question));
    }

    static String normalize(String question) {
        return question.strip().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }
}
