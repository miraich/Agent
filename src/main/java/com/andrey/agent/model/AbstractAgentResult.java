package com.andrey.agent.model;

import com.andrey.agent.enums.TaskStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public abstract class AbstractAgentResult {
    protected TaskStatus status;
    protected String error;
    protected String resolvedIp;
}
