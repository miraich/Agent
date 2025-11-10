package com.andrey.agent.service.entity;

import com.andrey.agent.model.AbstractCheckResult;

public interface RabbitService {
    void sendResult(AbstractCheckResult result, String taskId);
}
