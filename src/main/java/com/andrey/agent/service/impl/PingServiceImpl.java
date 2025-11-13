package com.andrey.agent.service.impl;

import com.andrey.agent.dto.PingResult;
import com.andrey.agent.exception.ping.PacketsNotReceivedException;
import com.andrey.agent.exception.ping.PingException;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

@Service
public class PingServiceImpl {

    public PingResult ping(String host) throws PingException, IOException {
        ProcessBuilder processBuilder = new ProcessBuilder("ping", "-c", "4", host);
        Process process = processBuilder.start();
        BufferedReader inputStreamErrors = new BufferedReader(new InputStreamReader(process.getErrorStream()));

        String output;
        if ((output = inputStreamErrors.readLine()) != null) {
            throw new PingException(output);
        }

        BufferedReader inputStream = new BufferedReader(new InputStreamReader(process.getInputStream()));
        PingResult pingResult = new PingResult();
        while ((output = inputStream.readLine()) != null) {
            System.out.println(output);
            parsePingOutput(output, pingResult);
        }
        return pingResult;
    }

    private void parsePingOutput(String output, PingResult pingResult) {
        if (output.contains("transmitted")) {
            String[] split = output.split(" ");
            pingResult.setPacketsTransmitted(Integer.parseInt(split[0]));
            if (Integer.parseInt(split[3]) == 0) {
                throw new PacketsNotReceivedException("Couldn't receive packets from host");
            }
            pingResult.setPacketsReceived(Integer.parseInt(split[3]));
        }

        if (output.contains("rtt")) {
            String[] split = output
                    .replace("rtt min/avg/max/mdev = ", "")
                    .replace(" ms", "")
                    .split("/");
            pingResult.setMin(Float.parseFloat(split[0]));
            pingResult.setAvg(Float.parseFloat(split[1]));
            pingResult.setMax(Float.parseFloat(split[2]));
        }
    }
}
