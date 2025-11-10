package com.andrey.agent.service.entity.impl;

import com.andrey.agent.model.AbstractCheckResult;
import com.andrey.agent.repository.RabbitRepository;
import com.andrey.agent.service.entity.RabbitService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RabbitServiceImpl implements RabbitService {
    private final RabbitRepository rabbitRepository;

    public void sendResult(AbstractCheckResult result, String taskId) {
        rabbitRepository.sendResult(result, taskId);
    }
}
