package com.andrey.agent.listener.impl;

import com.andrey.agent.dto.Task;
import com.andrey.agent.listener.CheckListener;
import com.andrey.agent.model.Agent;
import com.andrey.agent.service.entity.RabbitService;
import com.andrey.agent.service.impl.DnsServiceImpl;
import com.andrey.agent.service.impl.NormalizeUrlServiceImpl;
import com.andrey.agent.service.impl.ResolvingIpServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DnsListener implements CheckListener {
    private final RabbitService rabbitService;
    private final ResolvingIpServiceImpl resolvingIpService;
    private final NormalizeUrlServiceImpl normalizeUrlService;
    private final DnsServiceImpl dnsService;
    private final Agent agent;

    @Override
    @RabbitListener(queues = "#{@dnsTaskQueue}")
    public void performCheck(Task task) {
        System.out.println("taskId: " + task.getId() + ", url: " + task.getUrl() + ", type: " + task.getCheckType().toString());

        dnsService.dnsLookup(normalizeUrlService.normalizeHttpUrl(task.getUrl()).getHost());
//        rabbitService.sendResult(new IntermediateCheckResult(
//                        agent,
//                        new TcpAgentResult(
//                                null,
//                                null,
//                                null,
//                                null,
//                                TaskStatus.IN_PROGRESS
//                        )
//                ), task.getId().toString()
//        );

    }
}
