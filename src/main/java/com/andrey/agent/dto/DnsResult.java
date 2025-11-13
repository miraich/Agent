package com.andrey.agent.dto;

import java.util.List;

public record DnsResult(
        List<String> A,
        List<String> AAAA,
        List<String> MX,
        List<String> NS,
        List<String> TXT
) {
}
