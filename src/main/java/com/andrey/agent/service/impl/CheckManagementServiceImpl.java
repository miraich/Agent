package com.andrey.agent.service.impl;

import com.andrey.agent.service.CheckManagementService;
import com.andrey.agent.service.entity.HttpService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CheckManagementServiceImpl implements CheckManagementService {
    private final HttpService httpService;

    @Override
    public void performHttpCheck() {
        httpService.performCheck();
    }

    @Override
    public void performPingCheck() {

    }

    @Override
    public void performTcpCheck() {

    }

    @Override
    public void performTracerouteCheck() {

    }

    @Override
    public void performDnsCheck() {

    }
}
