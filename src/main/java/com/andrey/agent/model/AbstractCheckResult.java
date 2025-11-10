package com.andrey.agent.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public abstract class AbstractCheckResult {
    protected Agent agent;
    protected AbstractAgentResult result;
}
