package com.andrey.agent.model;

import com.andrey.agent.enums.TaskStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
public class HttpAgentResult extends AbstractAgentResult {
    private Integer statusCode;
    private Map<String, String> headers;
    private Long responseTimeMillis;

    public HttpAgentResult(Integer statusCode, String resolvedIp, Map<String, String> headers, Long responseTimeMillis,
                           String error, TaskStatus status) {
        this.statusCode = statusCode;
        this.headers = headers;
        this.responseTimeMillis = responseTimeMillis;
        super.resolvedIp = resolvedIp;
        super.error = error;
        super.status = status;
    }
}
