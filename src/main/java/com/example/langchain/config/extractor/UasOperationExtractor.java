package com.example.langchain.config.extractor;

import com.example.langchain.model.UasOperation;
import dev.langchain4j.service.UserMessage;

public interface UasOperationExtractor {
    @UserMessage("""
            
           Extract the info for the UasOperation described below.
           Return strictly only json, without any markup surrounding it.
           Here is the document describing UasOperation
           ---
            """)
    UasOperation extract(String context);
}
