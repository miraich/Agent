package com.andrey.agent.dto;

import com.andrey.agent.enums.CheckType;
import com.andrey.agent.enums.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class Task {
    private UUID id;
    private TaskStatus status;
    private CheckType checkType;
    private String url;
    private Instant createdAt;
}
