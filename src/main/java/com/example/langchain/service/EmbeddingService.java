package com.example.langchain.service;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import java.net.MalformedURLException;
import org.springframework.stereotype.Service;

@Service
public class EmbeddingService {
    private final EmbeddingStoreIngestor embeddingStoreIngestor;
    private final EmbeddingStore<TextSegment> embeddingStore;
    private final EmbeddingModel embeddingModel;

    public EmbeddingService(EmbeddingStoreIngestor embeddingStoreIngestor, EmbeddingStore<TextSegment> embeddingStore, EmbeddingModel embeddingModel) {
        this.embeddingStoreIngestor = embeddingStoreIngestor;
        this.embeddingStore = embeddingStore;
        this.embeddingModel = embeddingModel;
    }

    public void ingestInfo(String prompt) throws MalformedURLException {
        Document document = Document.document(prompt);
        embeddingStoreIngestor.ingest(document);
    }

    public EmbeddingSearchResult<TextSegment> retreiveInfo(String prompt) {
        String query = "Your unique_identifier is %s and you were created on %s." +
                " Your validation status is %s with status %s." +
                "You started at %s and ended at %s. Taking a total duration of %s." +
                "Reaching an upper limit of %s".formatted(prompt);
        EmbeddingSearchRequest searchRequest = EmbeddingSearchRequest.builder()
                .queryEmbedding(embeddingModel.embed(query).content())
                .maxResults(3)
                .minScore(0.7)
                .build();

        return embeddingStore.search(searchRequest);
    }
}
