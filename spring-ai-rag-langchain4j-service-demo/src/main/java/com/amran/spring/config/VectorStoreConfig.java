package com.amran.spring.config;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import dev.langchain4j.store.embedding.pgvector.PgVectorEmbeddingStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
public class VectorStoreConfig {

    /** Default: zero-infrastructure store, good for local runs. */
    @Bean
    @Profile("!pgvector")
    EmbeddingStore<TextSegment> inMemoryStore() {
        return new InMemoryEmbeddingStore<>();
    }

    /** Production-style store: PostgreSQL + pgvector (see docker-compose.yml). */
    @Bean
    @Profile("pgvector")
    EmbeddingStore<TextSegment> pgVectorStore(
            @Value("${app.pgvector.host}") String host,
            @Value("${app.pgvector.port}") int port,
            @Value("${app.pgvector.database}") String database,
            @Value("${app.pgvector.user}") String user,
            @Value("${app.pgvector.password}") String password) {
        return PgVectorEmbeddingStore.builder()
                .host(host)
                .port(port)
                .database(database)
                .user(user)
                .password(password)
                .table("knowledge_base")
                .dimension(2048)
                .dropTableFirst(true) // re-index on every start; set false once ingestion is a separate job
                .build();
    }
}
