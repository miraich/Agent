package com.andrey.agent.listener.impl;

import com.andrey.agent.dto.Task;
import com.andrey.agent.dto.TcpResult;
import com.andrey.agent.enums.TaskStatus;
import com.andrey.agent.model.Agent;
import com.andrey.agent.model.CheckResult;
import com.andrey.agent.model.IntermediateCheckResult;
import com.andrey.agent.model.ProgressAgentResult;
import com.andrey.agent.model.TcpAgentResult;
import com.andrey.agent.service.entity.RabbitService;
import com.andrey.agent.service.impl.NormalizeUrlServiceImpl;
import com.andrey.agent.service.impl.ResolvingIpServiceImpl;
import com.andrey.agent.service.impl.TcpServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.UnknownHostException;

@Service
@RequiredArgsConstructor
public class TcpListener {
    private final RabbitService rabbitService;
    private final ResolvingIpServiceImpl resolvingIpService;
    private final NormalizeUrlServiceImpl normalizeUrlService;
    private final TcpServiceImpl tcpService;
    private final Agent agent;

    @RabbitListener(queues = "#{@tcpTaskQueue}")
    public void performCheck(Task task) {
        System.out.println("taskId: " + task.getId() + ", url: " + task.getUrl() + ", type: " + task.getCheckType().toString());
        rabbitService.sendResult(new IntermediateCheckResult(
                        agent,
                        new ProgressAgentResult(
                                TaskStatus.IN_PROGRESS,
                                null,
                                null
                        )
                ), task.getId().toString()
        );
        try {
            String host = normalizeUrlService.normalizeHttpUrl(task.getUrl()).getHost();
            if (host == null) {
                throw new UnknownHostException(task.getUrl());
            }
            int port = normalizeUrlService.normalizeHttpUrl(task.getUrl()).getPort();
            if (port == -1) {
                port = 80;
            }
            TcpResult tcpResult;
            tcpResult = tcpService.connect(host, port);
            rabbitService.sendResult(new CheckResult(
                            agent,
                            new TcpAgentResult(
                                    tcpResult.getTcp(),
                                    tcpResult.getResponseTimeMillis(),
                                    resolvingIpService.getResolvedIp(host),
                                    null,
                                    TaskStatus.SUCCESS
                            )
                    ), task.getId().toString()
            );
        } catch (URISyntaxException e) {
            rabbitService.sendResult(new IntermediateCheckResult(
                            agent,
                            new ProgressAgentResult(
                                    TaskStatus.FAILED,
                                    e.getMessage(),
                                    null
                            )
                    ), task.getId().toString()
            );
        } catch (UnknownHostException e) {
            rabbitService.sendResult(new IntermediateCheckResult(
                            agent,
                            new ProgressAgentResult(
                                    TaskStatus.FAILED,
                                    "Unknown host:" + e.getMessage(),
                                    null
                            )
                    ), task.getId().toString()
            );
        } catch (IllegalArgumentException e) {
            rabbitService.sendResult(new IntermediateCheckResult(
                            agent,
                            new ProgressAgentResult(
                                    TaskStatus.FAILED,
                                    e.getMessage(),
                                    null
                            )
                    ), task.getId().toString()
            );
        } catch (IOException e) {
            rabbitService.sendResult(new IntermediateCheckResult(
                            agent,
                            new ProgressAgentResult(
                                    TaskStatus.FAILED,
                                    e.getMessage(),
                                    null
                            )
                    ), task.getId().toString()
            );
        }
    }
}
