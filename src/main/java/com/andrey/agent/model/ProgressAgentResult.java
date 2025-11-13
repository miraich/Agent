package com.andrey.agent.model;

import com.andrey.agent.enums.TaskStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProgressAgentResult extends AbstractAgentResult {
    public ProgressAgentResult(TaskStatus status, String error, String resolvedIp) {
        super(status, error, resolvedIp);
    }
}
