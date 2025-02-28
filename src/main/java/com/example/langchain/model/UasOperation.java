package com.example.langchain.model;

import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.Map;

public record UasOperation(
        String uniqueIdentifier,
        String name,
        String createdOn,
        String validationStatus,
        String status,
        String startTime,
        String endTime,
        String duration,
        Map<String, Object> metaData,
        Integer upperLimitAltitude,
        String uppdateLimitReference,
        String upperLimitUnit,
        String timeslotStatus,
        Boolean approved
) {
}
