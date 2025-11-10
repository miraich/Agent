package com.andrey.agent.service.impl;

import com.andrey.agent.dto.TcpResult;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;
import java.time.Duration;
import java.time.Instant;

@Service
public class TcpServiceImpl {

    public TcpResult tcpConnect(String host, int port) throws IOException, IllegalArgumentException {
        Instant start = Instant.now();
        try (Socket socket = new Socket()) {
            SocketAddress socketAddress = new InetSocketAddress(host, port);
            socket.connect(socketAddress, 5000);
            Long between = Duration.between(start, Instant.now()).toMillis();
            return new TcpResult("Connected", between);
        }
    }
}
