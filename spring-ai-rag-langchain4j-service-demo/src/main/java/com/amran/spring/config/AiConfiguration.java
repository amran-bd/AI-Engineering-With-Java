package com.amran.spring.config;

import com.amran.spring.ai.EnterpriseAssistant;
import com.amran.spring.ai.FraudAnalyst;
import com.amran.spring.domain.CustomerTools;
import com.amran.spring.metrics.TokenUsageListener;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.Capability;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.EmbeddingStore;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.List;
import java.util.Set;

@Configuration
@EnableConfigurationProperties(AiProperties.class)
public class AiConfiguration {

    @Bean
    ChatModel chatModel(AiProperties props, TokenUsageListener usageListener) {
        return OpenAiChatModel.builder()
                .baseUrl(props.baseUrl())
                .apiKey(props.apiKey())
                .modelName(props.chatModel())
                .temperature(props.temperature())
                .timeout(Duration.ofSeconds(60))
                .maxRetries(2)
                // Structured outputs (FraudAssessment record) use strict JSON schema.
                .supportedCapabilities(Set.of(Capability.RESPONSE_FORMAT_JSON_SCHEMA))
                .strictJsonSchema(true)
                .listeners(List.of(usageListener))
                .logRequests(true)
                .logResponses(true)
                .build();
    }

    @Bean
    EmbeddingModel embeddingModel(AiProperties props) {
        return OpenAiEmbeddingModel.builder()
                .baseUrl(props.baseUrl())
                .apiKey(props.apiKey())
                .modelName(props.embeddingModel()) // text-embedding-3-small -> 1536 dims
                .dimensions(2048)
                .logRequests(true)
                .logResponses(true)
                .build();
    }

    @Bean
    ContentRetriever contentRetriever(EmbeddingStore<TextSegment> store,
                                      EmbeddingModel embeddingModel,
                                      AiProperties props) {
        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(store)
                .embeddingModel(embeddingModel)
                .maxResults(props.rag().maxResults())
                .minScore(props.rag().minScore())
                .build();
    }

    /** RAG-backed assistant. Stateless (no chat memory) so answers are cacheable. */
    @Bean
    EnterpriseAssistant enterpriseAssistant(ChatModel model, ContentRetriever retriever) {
        return AiServices.builder(EnterpriseAssistant.class)
                .chatModel(model)
                .contentRetriever(retriever)
                .build();
    }

    /** Agent: can call enterprise tools and returns a typed result. */
    @Bean
    FraudAnalyst fraudAnalyst(ChatModel model, CustomerTools customerTools) {
        return AiServices.builder(FraudAnalyst.class)
                .chatModel(model)
                .tools(customerTools)
                .build();
    }
}
