package com.example.smart_doc.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import dev.langchain4j.store.embedding.qdrant.QdrantEmbeddingStore;

/** Connects to Qdrant (localhost by default, override with qdrant.host / qdrant.port). */
@Configuration
public class QdrantConfig {

    /** Builds the Qdrant embedding store bean. */
    @Bean
    public QdrantEmbeddingStore qdrantEmbeddingStore(
            @Value("${qdrant.host:localhost}") String host,
            @Value("${qdrant.port:6334}") int port) {

        return QdrantEmbeddingStore.builder()
                .host(host)
                .port(port)
                .collectionName("smartdoc_documents")
                .payloadTextKey("text")
                .useTls(false)
                .build();
    }
}
