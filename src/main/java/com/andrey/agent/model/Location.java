package com.andrey.agent.model;

import lombok.Builder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@Builder(toBuilder = true)
public record Location(
        String name,
        String hostIp,
        Double lat,
        Double lon
) {
}
