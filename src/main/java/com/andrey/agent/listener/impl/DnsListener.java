package com.andrey.agent.listener.impl;

import com.andrey.agent.dto.DnsResult;
import com.andrey.agent.dto.Task;
import com.andrey.agent.enums.TaskStatus;
import com.andrey.agent.model.Agent;
import com.andrey.agent.model.CheckResult;
import com.andrey.agent.model.DnsAgentResult;
import com.andrey.agent.model.IntermediateCheckResult;
import com.andrey.agent.model.ProgressAgentResult;
import com.andrey.agent.service.entity.RabbitService;
import com.andrey.agent.service.impl.DnsServiceImpl;
import com.andrey.agent.service.impl.NormalizeUrlServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.xbill.DNS.TextParseException;

import java.net.URISyntaxException;

@Service
@RequiredArgsConstructor
public class DnsListener {
    private final RabbitService rabbitService;
    private final NormalizeUrlServiceImpl normalizeUrlService;
    private final DnsServiceImpl dnsService;
    private final Agent agent;

    @RabbitListener(queues = "#{@dnsTaskQueue}")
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
            DnsResult dnsResult = dnsService.dnsLookup(normalizeUrlService.normalizeHttpUrl(task.getUrl()).getHost());

            rabbitService.sendResult(new CheckResult(
                            agent,
                            new DnsAgentResult(
                                    dnsResult.A(),
                                    dnsResult.AAAA(),
                                    dnsResult.MX(),
                                    dnsResult.NS(),
                                    dnsResult.TXT(),
                                    null,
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
        } catch (TextParseException e) {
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
