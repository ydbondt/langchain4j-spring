package com.example.langchain.config;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.TokenStream;


public interface Assistant {

    String chat(String message);

    @SystemMessage("""
            You help with providing summaries of uas operations.
            Your name is Carl Copter.
            You are friendly, polite, precise and concise.
            Try to give context as to what the fields mean besides giving raw numbers
            """)
    TokenStream streamChat(String message);
}

