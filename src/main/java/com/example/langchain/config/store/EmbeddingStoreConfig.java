package com.example.langchain.config.store;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EmbeddingStoreConfig {

    @Bean
    EmbeddingStore<TextSegment> inMemoryEmbeddingStoreConfig() {
        return new InMemoryEmbeddingStore<>()
;    }
}
