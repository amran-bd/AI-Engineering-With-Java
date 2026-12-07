package com.amran.spring.metrics;

import dev.langchain4j.model.chat.listener.ChatModelListener;
import dev.langchain4j.model.chat.listener.ChatModelResponseContext;
import dev.langchain4j.model.output.TokenUsage;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

/** Exposes LLM token usage at /actuator/prometheus as llm_tokens_total{type=...}. */
@Component
public class TokenUsageListener implements ChatModelListener {

    private final Counter inputTokens;
    private final Counter outputTokens;

    public TokenUsageListener(MeterRegistry registry) {
        this.inputTokens = Counter.builder("llm.tokens").tag("type", "input").register(registry);
        this.outputTokens = Counter.builder("llm.tokens").tag("type", "output").register(registry);
    }

    @Override
    public void onResponse(ChatModelResponseContext context) {
        TokenUsage usage = context.chatResponse().tokenUsage();
        if (usage == null) return;
        if (usage.inputTokenCount() != null) inputTokens.increment(usage.inputTokenCount());
        if (usage.outputTokenCount() != null) outputTokens.increment(usage.outputTokenCount());
    }
}
