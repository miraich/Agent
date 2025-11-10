package com.andrey.agent.dto;

import lombok.Builder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@Builder
public record Edns(
        String ip,
        String geo
) {
}
