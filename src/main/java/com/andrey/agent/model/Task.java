package com.andrey.agent.model;

import com.andrey.agent.enums.CheckType;
import com.andrey.agent.enums.TaskStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.TypeAlias;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class Task {
    @JsonProperty("taskId")
    private UUID id;
    private TaskStatus status;
    private CheckType checkType;
    private String url;
    private Instant createdAt;
}
