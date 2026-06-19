package com.example.langchain.config;

import com.example.langchain.services.integration.UasOperationRepository;
import com.example.langchain.tool.DbUasOperationTools;
import com.example.langchain.tool.UasOperationMcpTools;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.tool.ToolService;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiServicesConfig {

    @Bean
    public Assistant assistant(
            ChatModel chatLanguageModel,
            StreamingChatModel streamingChatLanguageModel,
            ContentRetriever contentRetriever,
            UasOperationRepository uasOperationRepository
    ) {
        return AiServices.builder(Assistant.class)
                .chatModel(chatLanguageModel)
                .streamingChatModel(streamingChatLanguageModel)
                .chatMemory(MessageWindowChatMemory.withMaxMessages(5))
                .contentRetriever(contentRetriever)
                .tools(new DbUasOperationTools(uasOperationRepository))
                .build();
    }

    @Bean
    public ToolCallbackProvider uasOperationMcpToolsProvider(UasOperationMcpTools tools) {
        return MethodToolCallbackProvider.builder().toolObjects(tools).build();
    }
}

