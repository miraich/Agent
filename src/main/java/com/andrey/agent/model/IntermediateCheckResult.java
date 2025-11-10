package com.andrey.agent.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class IntermediateCheckResult extends AbstractCheckResult {
    public IntermediateCheckResult(Agent agent, AbstractAgentResult abstractAgentResult) {
        super.agent = agent;
        super.result = abstractAgentResult;
    }
}
