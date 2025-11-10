package com.andrey.agent.listener;

import com.andrey.agent.dto.Task;

public interface CheckListener {
    void performCheck(Task task);
}
