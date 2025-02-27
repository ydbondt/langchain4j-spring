package com.example.langchain.service;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class EmbeddingService {
    private final EmbeddingStoreIngestor embeddingStoreIngestor;

    public EmbeddingService(EmbeddingStoreIngestor embeddingStoreIngestor) {
        this.embeddingStoreIngestor = embeddingStoreIngestor;
    }

    public void ingestInfo(String prompt) throws MalformedURLException {
        Document document = Document.document(prompt);
        embeddingStoreIngestor.ingest(document);
    }
}
