package com.andrey.agent.service.impl;

import com.andrey.agent.dto.Hop;
import com.andrey.agent.dto.Host;
import com.andrey.agent.dto.TracerouteResult;
import com.andrey.agent.exception.traceroute.TracerouteException;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

@Service
public class TracerouteServiceImpl {

    public TracerouteResult traceroute(String host) throws IOException, TracerouteException {
        ProcessBuilder processBuilder = new ProcessBuilder("mtr", "-n", "-u", "--report", "-c 3", host);
        Process process = processBuilder.start();
        BufferedReader inputStreamErrors = new BufferedReader(new InputStreamReader(process.getErrorStream()));

        String line;
        if ((line = inputStreamErrors.readLine()) != null) {
            throw new TracerouteException(line);
        }

        BufferedReader inputStream = new BufferedReader(new InputStreamReader(process.getInputStream()));
        TracerouteResult tracerouteResult = new TracerouteResult(new ArrayList<>());

        while ((line = inputStream.readLine()) != null) {
            System.out.println(line);
            parseTracerouteOutput(line, tracerouteResult);
        }
        return tracerouteResult;
    }

    private void parseTracerouteOutput(String line, TracerouteResult tracerouteResult) {
        line = line.trim();

        if (line.contains("Start") || line.contains("HOST")) {
            return;
        }

        if (!line.contains("|--") && line.contains(".")) {
            Hop lastHop = tracerouteResult.getHops().getLast();
            lastHop.getHosts().add(new Host(line, null));
            return;
        }

        String[] split = line.split("\\s+");

        String host = split[1];
        if (host.contains("???")) {
            Hop hop = new Hop();
            hop.setResponded(false);
            tracerouteResult.getHops().add(hop);
            return;
        }

        String loss = split[2];
        Integer snt = Integer.parseInt(split[3]);
        Float avg = Float.parseFloat(split[5]);
        Float best = Float.parseFloat(split[6]);
        Float wrst = Float.parseFloat(split[7]);

        List<Host> hosts = new ArrayList<>();
        hosts.add(new Host(host, null));

        tracerouteResult.getHops().add(new Hop(
                hosts,
                loss,
                snt,
                avg,
                best,
                wrst,
                true
        ));
    }
}
