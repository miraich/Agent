package com.andrey.agent.listener.impl;

import com.andrey.agent.dto.Task;
import com.andrey.agent.enums.TaskStatus;
import com.andrey.agent.listener.CheckListener;
import com.andrey.agent.model.Agent;
import com.andrey.agent.model.CheckResult;
import com.andrey.agent.model.HttpAgentResult;
import com.andrey.agent.model.IntermediateCheckResult;
import com.andrey.agent.service.entity.RabbitService;
import com.andrey.agent.service.impl.NormalizeUrlServiceImpl;
import com.andrey.agent.service.impl.ResolvingIpServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class HttpListener implements CheckListener {
    private final RestTemplate restTemplate;
    private final RabbitService rabbitService;
    private final ResolvingIpServiceImpl resolvingIpService;
    private final NormalizeUrlServiceImpl normalizeUrlService;
    private final Agent agent;

    @Override
    @RabbitListener(queues = "#{@httpTaskQueue}")
    public void performCheck(Task task) {
        System.out.println("taskId: " + task.getId() + ", url: " + task.getUrl() + ", type: " + task.getCheckType().toString());
        try {
            rabbitService.sendResult(new IntermediateCheckResult(
                            agent,
                            new HttpAgentResult(
                                    null,
                                    null,
                                    null,
                                    null,
                                    null,
                                    TaskStatus.IN_PROGRESS
                            )
                    ), task.getId().toString()
            );
            Instant start = Instant.now();
            ResponseEntity<String> response = restTemplate.getForEntity(normalizeUrlService
                    .normalizeHttpUrl(task.getUrl()).toString(), String.class);
            Long between = Duration.between(start, Instant.now()).toMillis();

            rabbitService.sendResult(new CheckResult(
                            agent,
                            new HttpAgentResult(
                                    response.getStatusCode().value(),
                                    resolvingIpService.getResolvedIp(normalizeUrlService.normalizeHttpUrl(task.getUrl()).getHost()),
                                    response.getHeaders().toSingleValueMap(),
                                    between,
                                    null,
                                    TaskStatus.SUCCESS
                            )
                    ), task.getId().toString()
            );
        } catch (RestClientResponseException e) {
            rabbitService.sendResult(new IntermediateCheckResult(
                            agent,
                            new HttpAgentResult(
                                    e.getStatusCode().value(),
                                    null,
                                    null,
                                    null,
                                    e.getMessage(),
                                    TaskStatus.FAILED
                            )
                    ), task.getId().toString()
            );
        } catch (ResourceAccessException e) {
            rabbitService.sendResult(new IntermediateCheckResult(
                            agent,
                            new HttpAgentResult(
                                    null,
                                    null,
                                    null,
                                    null,
                                    e.getMessage(),
                                    TaskStatus.FAILED
                            )
                    ), task.getId().toString()
            );
        }
    }
}
