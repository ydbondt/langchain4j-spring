package com.example.langchain.service;

import com.example.langchain.config.Assistant;
import com.example.langchain.config.extractor.UasOperationExtractor;
import com.example.langchain.model.UasOperation;
import com.nimbusds.jose.shaded.gson.Gson;
import com.nimbusds.jose.shaded.gson.GsonBuilder;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.chat.response.StreamingChatResponseHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

@Slf4j
@Service
public class ChatService {
    private final ChatModel chatLanguageModel;
    private final StreamingChatModel streamingChatLanguageModel;
    private final Assistant assistant;
    private final UasOperationExtractor uasOperationExtractor;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public ChatService(ChatModel chatLanguageModel, StreamingChatModel streamingChatLanguageModel, Assistant assistant, UasOperationExtractor uasOperationExtractor) {
        this.chatLanguageModel = chatLanguageModel;
        this.streamingChatLanguageModel = streamingChatLanguageModel;
        this.assistant = assistant;
        this.uasOperationExtractor = uasOperationExtractor;
    }

    public String chat(String prompt) {
        return chatLanguageModel.chat(prompt);
    }

    public Flux<String> streamChat(String prompt) {
        Sinks.Many<String> sink = Sinks.many().unicast().onBackpressureBuffer();

        streamingChatLanguageModel.chat(prompt, new StreamingChatResponseHandler() {
            @Override
            public void onPartialResponse(String s) {
                sink.tryEmitNext(s);
            }

            @Override
            public void onCompleteResponse(ChatResponse chatResponse) {
                sink.tryEmitComplete();
            }

            @Override
            public void onError(Throwable error) {
                sink.tryEmitError(error);
            }
        });

        return sink.asFlux();
    }

    public Flux<String> streamAssistant(String prompt) {
        Sinks.Many<String> sink = Sinks.many().unicast().onBackpressureBuffer();

        assistant.streamChat(prompt)
                .onPartialResponse(sink::tryEmitNext)
                .onCompleteResponse(c -> sink.tryEmitComplete())
                .onError(sink::tryEmitError)
                .start();

        return sink.asFlux();
    }

    public String extractUasOperation(String context) {
        log.info("Extracting context to json {}", context);
        UasOperation extract = uasOperationExtractor.extract(context);
        return gson.toJson(extract);
    }
}
