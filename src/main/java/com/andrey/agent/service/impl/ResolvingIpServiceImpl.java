package com.andrey.agent.service.impl;

import org.springframework.stereotype.Service;

import java.net.InetAddress;
import java.net.UnknownHostException;

@Service
public class ResolvingIpServiceImpl {
    public String getResolvedIp(String host) {
        try {
            InetAddress[] addresses = InetAddress.getAllByName(host);
            return addresses[0].getHostAddress();
        } catch (UnknownHostException e) {
            e.printStackTrace();
        }
        return null;
    }
}
