package com.andrey.agent.exception.ping;

public class PacketsNotReceivedException extends PingException {
    public PacketsNotReceivedException(String message) {
        super(message);
    }
}
