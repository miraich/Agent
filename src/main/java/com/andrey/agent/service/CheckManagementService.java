package com.andrey.agent.service;

public interface CheckManagementService {
    void performHttpCheck();

    void performPingCheck();

    void performTcpCheck();

    void performTracerouteCheck();

    void performDnsCheck();
}
