package com.andrey.agent.model;

import com.andrey.agent.dto.Hop;
import com.andrey.agent.enums.TaskStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class TracerouteAgentResult extends AbstractAgentResult {
    private List<Hop> hops;

    public TracerouteAgentResult(List<Hop> hops, String resolvedIp, String error, TaskStatus status) {
        this.hops = hops;
        super.resolvedIp = resolvedIp;
        super.error = error;
        super.status = status;
    }
}
