package com.andrey.agent.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class PingResult {
    private Integer packetsTransmitted;
    private Integer packetsReceived;
    private Float min;
    private Float avg;
    private Float max;
    private String error;
}
