package com.example.langchain.controllers;

import com.example.langchain.service.ChatService;
import com.example.langchain.service.EmbeddingService;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import dev.hilla.Endpoint;
import java.net.MalformedURLException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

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

    /**
     * This is the endpoint we can push data into to give the AI context
     * @param prompt info for the LLM to use as context
     * @return success message
     */
    @PostMapping("/ingest-data")
    public String ingestInfo(@RequestParam String prompt) {
        try {
            embeddingService.ingestInfo(prompt);
        } catch (MalformedURLException e) {
            throw new RuntimeException(e);
        }
        return "Prompt ingested successfully!";
    }
}
