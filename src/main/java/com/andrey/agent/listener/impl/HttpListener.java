package com.andrey.agent.listener.impl;

import com.andrey.agent.dto.Task;
import com.andrey.agent.enums.TaskStatus;
import com.andrey.agent.model.Agent;
import com.andrey.agent.model.CheckResult;
import com.andrey.agent.model.HttpAgentResult;
import com.andrey.agent.model.IntermediateCheckResult;
import com.andrey.agent.model.ProgressAgentResult;
import com.andrey.agent.model.ProgressHttpAgentResult;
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

import java.net.URISyntaxException;
import java.time.Duration;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class HttpListener {
    private final RestTemplate restTemplate;
    private final RabbitService rabbitService;
    private final ResolvingIpServiceImpl resolvingIpService;
    private final NormalizeUrlServiceImpl normalizeUrlService;
    private final Agent agent;

    @RabbitListener(queues = "#{@httpTaskQueue}")
    public void performCheck(Task task) {
        System.out.println("taskId: " + task.getId() + ", url: " + task.getUrl() + ", type: " + task.getCheckType().toString());
        try {
            rabbitService.sendResult(new IntermediateCheckResult(
                            agent,
                            new ProgressAgentResult(
                                    TaskStatus.IN_PROGRESS,
                                    null,
                                    null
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
        } catch (URISyntaxException e) {
            rabbitService.sendResult(new IntermediateCheckResult(
                            agent,
                            new ProgressAgentResult(
                                    TaskStatus.FAILED,
                                    e.getMessage(),
                                    null
                            )
                    ), task.getId().toString()
            );
        } catch (RestClientResponseException e) {
            rabbitService.sendResult(new IntermediateCheckResult(
                            agent,
                            new ProgressHttpAgentResult(
                                    e.getStatusCode().value(),
                                    TaskStatus.FAILED,
                                    e.getMessage(),
                                    null
                            )
                    ), task.getId().toString()
            );
        } catch (ResourceAccessException e) {
            rabbitService.sendResult(new IntermediateCheckResult(
                            agent,
                            new ProgressAgentResult(
                                    TaskStatus.FAILED,
                                    e.getMessage(),
                                    null
                            )
                    ), task.getId().toString()
            );
        }
    }
}
