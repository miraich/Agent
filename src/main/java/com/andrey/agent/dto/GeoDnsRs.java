package com.andrey.agent.dto;

import lombok.Builder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@Builder
public record GeoDnsRs(
        Dns dns,
        Edns edns
) {
}
