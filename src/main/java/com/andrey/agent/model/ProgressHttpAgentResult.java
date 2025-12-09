package com.andrey.agent.model;

import com.andrey.agent.enums.TaskStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProgressHttpAgentResult extends AbstractAgentResult {
    Integer statusCode;

    public ProgressHttpAgentResult(Integer statusCode, TaskStatus status, String error, String resolvedIp) {
        super(status, error, resolvedIp);
        this.statusCode = statusCode;
    }
}
