package com.amran.spring.rag;

import com.amran.spring.config.AiProperties;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Loads classpath:knowledge/*.txt, splits, embeds and stores them once at startup. */
@Component
@ConditionalOnProperty(name = "app.ai.ingest-on-startup", havingValue = "true", matchIfMissing = true)
public class KnowledgeIngestor implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(KnowledgeIngestor.class);

    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore<TextSegment> store;
    private final AiProperties props;

    public KnowledgeIngestor(EmbeddingModel embeddingModel, EmbeddingStore<TextSegment> store, AiProperties props) {
        this.embeddingModel = embeddingModel;
        this.store = store;
        this.props = props;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        Resource[] resources = new PathMatchingResourcePatternResolver().getResources("classpath:knowledge/*.txt");
        List<Document> documents = new ArrayList<>(resources.length);
        for (Resource resource : resources) {
            try (InputStream in = resource.getInputStream()) {
                String text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                documents.add(Document.from(text, Metadata.from("source", resource.getFilename())));
            }
        }
        if (documents.isEmpty()) {
            log.warn("No knowledge documents found under classpath:knowledge/");
            return;
        }

        EmbeddingStoreIngestor.builder()
                .documentSplitter(DocumentSplitters.recursive(props.rag().chunkSize(), props.rag().chunkOverlap()))
                .embeddingModel(embeddingModel)
                .embeddingStore(store)
                .build()
                .ingest(documents); // embeds all segments in batches

        log.info("Ingested {} knowledge documents", documents.size());
    }
}
