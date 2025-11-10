package com.andrey.agent.model;

import com.andrey.agent.enums.TaskStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class TcpAgentResult extends AbstractAgentResult {
    private String tcp;
    private Long responseTimeMillis;

    public TcpAgentResult(String tcp, Long responseTimeMillis, String resolvedIp, String error, TaskStatus status) {
        this.tcp = tcp;
        this.responseTimeMillis = responseTimeMillis;
        super.resolvedIp = resolvedIp;
        super.error = error;
        super.status = status;
    }
}
