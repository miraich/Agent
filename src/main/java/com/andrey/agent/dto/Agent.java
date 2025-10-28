package com.andrey.agent.dto;

public record Agent(
        String id,
        String where,
        String ip,
        String coordinates
) {
}
