package com.andrey.agent.service.entity.impl;

import com.andrey.agent.repository.RedisRepository;
import com.andrey.agent.service.entity.RedisService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RedisServiceImpl implements RedisService {
    private final RedisRepository redisTemplate;

    public void read() {
        redisTemplate.read();
    }
}
