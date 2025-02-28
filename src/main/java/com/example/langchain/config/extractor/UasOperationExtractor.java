package com.example.langchain.config.extractor;

import com.example.langchain.model.UasOperation;
import dev.langchain4j.service.UserMessage;

public interface UasOperationExtractor {
    @UserMessage("""
            
           Extract the info for the UasOperation described below.
           Return strictly only json, without any markup surrounding it.
           The context json in snake case, transform the field names to camel case. Omit all info that is not defined in the document.
           Transform start_time, end_time and created_on to human readable format in UTC time.
           Duration should be formatted as hh - mm - ss
           Here is the document describing UasOperation
           ---
            """)
    UasOperation extract(String context);
}
