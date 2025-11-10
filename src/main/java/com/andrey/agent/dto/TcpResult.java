package com.andrey.agent.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class TcpResult {
    private String tcp;
    private Long responseTimeMillis;
}
