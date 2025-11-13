package com.andrey.agent.listener.impl;

import com.andrey.agent.dto.PingResult;
import com.andrey.agent.dto.Task;
import com.andrey.agent.enums.TaskStatus;
import com.andrey.agent.exception.ping.PacketsNotReceivedException;
import com.andrey.agent.exception.ping.PingException;
import com.andrey.agent.model.Agent;
import com.andrey.agent.model.CheckResult;
import com.andrey.agent.model.IntermediateCheckResult;
import com.andrey.agent.model.PingAgentResult;
import com.andrey.agent.model.ProgressAgentResult;
import com.andrey.agent.service.entity.RabbitService;
import com.andrey.agent.service.impl.NormalizeUrlServiceImpl;
import com.andrey.agent.service.impl.PingServiceImpl;
import com.andrey.agent.service.impl.ResolvingIpServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URISyntaxException;

@Service
@RequiredArgsConstructor
public class PingListener {
    private final RabbitService rabbitService;
    private final Agent agent;
    private final PingServiceImpl pingService;
    private final ResolvingIpServiceImpl resolvingIpService;
    private final NormalizeUrlServiceImpl normalizeUrlService;

    @RabbitListener(queues = "#{@pingTaskQueue}")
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
            PingResult pingResult = pingService.ping(normalizeUrlService.normalizeHttpUrl(task.getUrl()).getHost());
            System.out.println(pingResult);

            rabbitService.sendResult(new CheckResult(
                            agent,
                            new PingAgentResult(
                                    pingResult.getPacketsTransmitted(),
                                    pingResult.getPacketsReceived(),
                                    pingResult.getMin(),
                                    pingResult.getAvg(),
                                    pingResult.getMax(),
                                    resolvingIpService.getResolvedIp(normalizeUrlService.normalizeHttpUrl(task.getUrl()).getHost()),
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
        } catch (PacketsNotReceivedException e) {
            rabbitService.sendResult(new IntermediateCheckResult(
                            agent,
                            new ProgressAgentResult(
                                    TaskStatus.FAILED,
                                    e.getMessage(),
                                    null
                            )
                    ), task.getId().toString()
            );
        } catch (PingException e) {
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
