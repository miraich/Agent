package com.andrey.agent.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder(toBuilder = true)
public class Hop {
    private List<Host> hosts;
    private String loss;
    private Integer packetsTransmitted;
    private Float avg;
    private Float min;
    private Float max;
    private boolean isResponded;
}
