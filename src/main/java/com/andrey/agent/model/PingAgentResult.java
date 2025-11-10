package com.andrey.agent.model;

import com.andrey.agent.enums.TaskStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PingAgentResult extends AbstractAgentResult {
    private Integer packetsTransmitted;
    private Integer packetsReceived;
    private Float min;
    private Float avg;
    private Float max;

    public PingAgentResult(Integer packetsTransmitted, Integer packetsReceived, Float min, Float avg, Float max,
                           String resolvedIp, String error, TaskStatus status) {

        this.packetsTransmitted = packetsTransmitted;
        this.packetsReceived = packetsReceived;
        this.min = min;
        this.avg = avg;
        this.max = max;
        super.resolvedIp = resolvedIp;
        super.error = error;
        super.status = status;
    }
}
