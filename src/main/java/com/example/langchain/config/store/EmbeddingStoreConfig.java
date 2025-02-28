package com.example.langchain.config.store;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import dev.langchain4j.store.embedding.pgvector.PgVectorEmbeddingStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EmbeddingStoreConfig {

//    @Bean
//    EmbeddingStore<TextSegment> inMemoryEmbeddingStoreConfig() {
//        return new InMemoryEmbeddingStore<>();
//    }

    @Bean
    EmbeddingStore<TextSegment> pgVectorEmbeddingStoreConfig() {
        return PgVectorEmbeddingStore.builder()
                .host("localhost")
                .port(54325)
                .database("postgres")
                .user("my_user")
                .password("my_password")
                .table("my_embeddings")
                .dimension(768)//based on nomic-embed-text https://docs.nomic.ai/atlas/embeddings-and-retrieval/text-embedding#:~:text=Nomic%20Embed%20with%20support%20for,%2C%20256%2C%20128%20and%2064.&text=A%20multilingual%20text%20embedding%20that%20supports%20over%2070%20languages.
                .build();
    }

}
