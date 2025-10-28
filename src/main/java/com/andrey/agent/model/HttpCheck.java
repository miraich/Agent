package com.andrey.agent.model;

import com.andrey.agent.enums.TaskStatus;
import lombok.Builder;
import lombok.extern.jackson.Jacksonized;

import java.util.Map;

@Jacksonized
@Builder(toBuilder = true)
public record HttpCheck(
        TaskStatus status,
        Location location,
        Integer statusCode,
        Map<String, String> headers,
        Long responseTimeMillis,
        String ipAddress,
        String error
) {
}
