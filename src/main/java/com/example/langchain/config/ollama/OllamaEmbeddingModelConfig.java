package com.example.langchain.config.ollama;


import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.ollama.OllamaEmbeddingModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OllamaEmbeddingModelConfig {
    @Value("${ollama.base-url}")
    private String baseURL;

    @Value("${ollama.embedding-model-name}")
    private String embeddingModelName;

    @Bean
    public EmbeddingModel ollamaEmbeddingModel() {
        return new OllamaEmbeddingModel.OllamaEmbeddingModelBuilder()
                .baseUrl(baseURL)
                .modelName(embeddingModelName)
                .logRequests(true)
                .logResponses(true)
                .build();
    }
}
