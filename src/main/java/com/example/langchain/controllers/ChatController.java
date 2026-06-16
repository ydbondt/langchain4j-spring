package com.example.langchain.controllers;

import com.example.langchain.service.ChatService;
import com.example.langchain.service.EmbeddingService;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import dev.hilla.Endpoint;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import java.net.MalformedURLException;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.internal.constraintvalidators.bv.NotBlankValidator;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@Slf4j
@RestController
@Endpoint
@AnonymousAllowed
public class ChatController {
    private final ChatService chatService;
    private final EmbeddingService embeddingService;

    public ChatController(ChatService chatService, EmbeddingService embeddingService) {
        this.chatService = chatService;
        this.embeddingService = embeddingService;
    }

    @GetMapping("/chat")
    public String chat(@RequestParam String prompt) {
        return chatService.chat(prompt);
    }

    @GetMapping(value = "/stream-chat", produces = "text/event-stream")
    public Flux<String> streamChat(@RequestParam String prompt) {
        return chatService.streamChat(prompt);
    }

    @GetMapping(value = "/stream-assistant", produces = "text/event-stream")
    public Flux<String> streamAssistant(@RequestParam String prompt) {
        return chatService.streamAssistant(prompt);
    }


    @PostMapping("/ingest-data")
    public String ingestInfo(@RequestParam String prompt) {
        embeddingService.ingestInfo(prompt);
        return "Prompt ingested successfully!";
    }


    @PostMapping(value = "/ingest-operation")
    public String ingestOperation(@RequestParam String prompt) {
        return embeddingService.ingestFromOperationQuery(prompt);
    }

    @GetMapping("/extract-data")
    public String extractData(String prompt) {
        if (!prompt.isBlank()) {
            StringBuilder stringBuilder = new StringBuilder();
            EmbeddingSearchResult<TextSegment> context = embeddingService.retreiveInfo(prompt);
            for (EmbeddingMatch<TextSegment> match : context.matches()) {
                log.info("Appending match to output result prior to record extraction {}", match.embedded());
                stringBuilder.append(match.embedded()).append("\n");
            }
            return chatService.extractUasOperation(stringBuilder.toString());
        }
        return "Prompt cannot be empty, try again!";
    }
}
