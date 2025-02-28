package com.example.langchain.model;

import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.Map;

public record UasOperation(
        String uniqueIdentifier,
        String name,
        ZonedDateTime createdOn,
        String validationStatus,
        String status,
        ZonedDateTime startTime,
        ZonedDateTime endTime,
        Duration duration,
        Map<String, Object> metaData,
        int upperLimitAltitude,
        String uppdateLimitReference,
        String upperLimitUnit,
        String timeslotStatus,
        boolean approved
) {
}
