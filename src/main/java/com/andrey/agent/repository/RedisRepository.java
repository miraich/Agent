package com.andrey.agent.repository;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.connection.stream.StreamReadOptions;
import org.springframework.data.redis.connection.stream.StreamRecords;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class RedisRepository {
    private final RedisTemplate<String, String> redisTemplate;

    private static final String TASK_STREAM = "check-tasks";
    private static final String RESULT_STREAM = "check-results";

    public static final String AGENT_ID = UUID.randomUUID().toString();
    private static final String AGENT_GROUP = "agent-group:" + UUID.randomUUID();

    @PostConstruct
    public void init() {
        try {
            redisTemplate.opsForStream()
                    .createGroup(TASK_STREAM, AGENT_GROUP);
            System.out.println("Created consumer group 'agents-group'");
        } catch (Exception e) {
            System.out.println("Group 'agents-group' already exists or stream not found: " + e.getMessage());
        }
    }

    public List<MapRecord<String, Object, Object>> read() {
        return redisTemplate.opsForStream().read(
                Consumer.from(AGENT_GROUP, AGENT_ID),
                StreamReadOptions.empty().block(Duration.ofSeconds(1)).count(1),
                StreamOffset.create(TASK_STREAM, ReadOffset.lastConsumed())
        );
    }

    public Long acknowledge(MapRecord<String, Object, Object> task) {
        return redisTemplate.opsForStream().acknowledge(TASK_STREAM, AGENT_GROUP, task.getId());
    }

    public void sendResult(Map<String, String> result, String taskId) {
        redisTemplate.opsForStream().add(StreamRecords.mapBacked(result).withStreamKey(RESULT_STREAM + ":" + taskId));
    }
}
