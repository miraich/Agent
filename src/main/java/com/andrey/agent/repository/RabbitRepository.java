package com.andrey.agent.repository;

import com.andrey.agent.config.RabbitConfig;
import com.andrey.agent.model.AbstractCheckResult;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Repository;

import static com.andrey.agent.config.RabbitConfig.RESULT_ROUTING_KEY;

@Repository
@RequiredArgsConstructor
public class RabbitRepository {
    private final RabbitTemplate rabbitTemplate;


    public void sendResult(AbstractCheckResult result, String taskId) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitConfig.RESULT_EXCHANGE,
                    RESULT_ROUTING_KEY + taskId,
                    result
            );
        } catch (AmqpException e) {
            e.printStackTrace();
        }
    }
}
