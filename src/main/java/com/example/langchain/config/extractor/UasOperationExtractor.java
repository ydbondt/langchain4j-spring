package com.example.langchain.config.extractor;

import com.example.langchain.model.UasOperation;
import dev.langchain4j.service.UserMessage;

public interface UasOperationExtractor {
    @UserMessage("""
           Extract the info for the UasOperation described below.
           Return strictly only json, without any markup surrounding it.
           The context json in snake case, transform the field names to camel case. Omit all info that is not defined in the document.
           Here is the document describing UasOperation
           ---
           {{it}}
            """)
    UasOperation extract(String context);
}
