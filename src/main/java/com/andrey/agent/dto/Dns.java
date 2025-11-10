package com.andrey.agent.dto;

import lombok.Builder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@Builder
public record Dns(
        String ip,
        String geo
) {
}
