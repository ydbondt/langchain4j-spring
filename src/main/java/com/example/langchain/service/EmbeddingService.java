package com.example.langchain.service;

import com.example.langchain.services.integration.UasOperation;
import com.example.langchain.services.integration.UasOperationRepository;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import java.net.MalformedURLException;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EmbeddingService {
    private final EmbeddingStoreIngestor embeddingStoreIngestor;
    private final EmbeddingStore<TextSegment> embeddingStore;
    private final EmbeddingModel embeddingModel;
    private final UasOperationRepository uasOperationRepository;
    private final Gson gson = new GsonBuilder().create();

    public EmbeddingService(EmbeddingStoreIngestor embeddingStoreIngestor, EmbeddingStore<TextSegment> embeddingStore, EmbeddingModel embeddingModel, UasOperationRepository uasOperationRepository) {
        this.embeddingStoreIngestor = embeddingStoreIngestor;
        this.embeddingStore = embeddingStore;
        this.embeddingModel = embeddingModel;
        this.uasOperationRepository = uasOperationRepository;
    }

    public void ingestInfo(String prompt) {
        Document document = Document.from(prompt);
        embeddingStoreIngestor.ingest(document);
    }

    public String ingestFromOperationQuery(String prompt) {
        Optional<UasOperation> operation = uasOperationRepository.findByNameContainsIgnoreCase(prompt);
        if (operation.isPresent()) {
            String json = gson.toJson(operation.get());
            log.info("Parsed json for operation with name {} {}", prompt, json);

            Document document = Document.from(json);
            embeddingStoreIngestor.ingest(document);

            return json;
        }
        log.error("Could not find operation for name {}, skipping Document creation", prompt);
        return "No operation found for name";
    }

    public EmbeddingSearchResult<TextSegment> retreiveInfo(String prompt) {
        String query = """
        Your uas operation name is %s.
        What is your name, unique_identifier, created_on, validation_status, status. start_time, end_time, meta_data, upper_limit_altitude, upper_limit_unit, upper_limit_reference, timeslot_status and approved
        """
                .formatted(prompt);


        log.info("Searching embedded store for query {}", query);
        EmbeddingSearchRequest searchRequest = EmbeddingSearchRequest.builder()
                .queryEmbedding(embeddingModel.embed(query).content())
                .maxResults(3)
                .minScore(0.7)
                .build();

        return embeddingStore.search(searchRequest);
    }
}
