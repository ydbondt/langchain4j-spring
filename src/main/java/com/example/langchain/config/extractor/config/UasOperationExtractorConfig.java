package com.example.langchain.config.extractor.config;

import com.example.langchain.config.extractor.UasOperationExtractor;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.service.AiServices;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UasOperationExtractorConfig {

    @Bean
    public UasOperationExtractor uasOperationExtractor(ChatModel chatModel) {
        return AiServices.create(UasOperationExtractor.class, chatModel);
    }
}
