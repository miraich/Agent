package com.andrey.agent.service.entity.impl;

import com.andrey.agent.dto.Agent;
import com.andrey.agent.enums.TaskStatus;
import com.andrey.agent.model.Task;
import com.andrey.agent.repository.RedisRepository;
import com.andrey.agent.service.entity.HttpService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class HttpServiceImpl implements HttpService {
    private final RestTemplate restTemplate;
    private final RedisRepository redisRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Scheduled(fixedDelay = 1000)
    public void performCheck() {
        Task task = null;
        var tasksRecords = redisRepository.read();

        if (tasksRecords == null) return;

        for (var taskRecord : tasksRecords) {
            try {
                Map<Object, Object> raw = taskRecord.getValue();
                task = objectMapper.convertValue(raw, Task.class);

                System.out.println("taskId: " + task.getId() + ", url: " + task.getUrl() + ", type: " + task.getCheckType().toString());


                redisRepository.sendResult(Map.of(
                                "taskId", task.getId().toString(),
                                "agent", objectMapper.writeValueAsString(new Agent(RedisRepository.AGENT_ID, "RU", "123.45.321", "534543.234")), //todo
                                "status", TaskStatus.IN_PROGRESS.toString()
                        ), task.getId().toString()
                );


                Instant start = Instant.now();
                ResponseEntity<String> response = restTemplate.getForEntity(task.getUrl(), String.class);

//                try {
//                    Thread.sleep(5000);
//                } catch (InterruptedException e) {
//                    e.printStackTrace();
//                }

                Long duration = Duration.between(start, Instant.now()).toMillis();

                redisRepository.sendResult(Map.of(
                                "taskId", task.getId().toString(),
                                "responseTimeMillis", duration.toString(),
                                "status", TaskStatus.SUCCESS.toString(),
                                "code", String.valueOf(response.getStatusCode().value()),
                                "ip", "225.45.34.21",
                                "agent", objectMapper.writeValueAsString(new Agent(RedisRepository.AGENT_ID, "RU", "123.45.321", "534543.234")), //todo
                                "headers", objectMapper.writeValueAsString(response.getHeaders().toSingleValueMap())
                        ), task.getId().toString()
                );

                System.out.println("agentId: " + RedisRepository.AGENT_ID);
            } catch (RestClientException e) {
                try {
                    redisRepository.sendResult(Map.of(
                                    "taskId", task.getId().toString(),
                                    "agent", objectMapper.writeValueAsString(new Agent(RedisRepository.AGENT_ID, "RU", "123.45.321", "534543.234")),
                                    "status", TaskStatus.FAILED.toString(),
                                    "error", e.getMessage()
                            ), task.getId().toString()
                    );
                } catch (JsonProcessingException ex) {
                    ex.printStackTrace();
                }
            } catch (JsonProcessingException e) {
                e.printStackTrace();
            }
            var aff = redisRepository.acknowledge(taskRecord);
        }
    }
}
