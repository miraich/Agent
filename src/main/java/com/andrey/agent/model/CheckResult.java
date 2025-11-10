package com.andrey.agent.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CheckResult extends AbstractCheckResult {

    public CheckResult(Agent agent, AbstractAgentResult abstractAgentResult) {
        super.agent = agent;
        super.result = abstractAgentResult;
    }
}
