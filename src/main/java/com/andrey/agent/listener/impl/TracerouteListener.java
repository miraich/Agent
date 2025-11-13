package com.andrey.agent.listener.impl;

import com.andrey.agent.dto.GeoRs;
import com.andrey.agent.dto.Hop;
import com.andrey.agent.dto.Host;
import com.andrey.agent.dto.Task;
import com.andrey.agent.dto.TracerouteResult;
import com.andrey.agent.enums.TaskStatus;
import com.andrey.agent.exception.traceroute.TracerouteException;
import com.andrey.agent.model.Agent;
import com.andrey.agent.model.CheckResult;
import com.andrey.agent.model.IntermediateCheckResult;
import com.andrey.agent.model.Location;
import com.andrey.agent.model.ProgressAgentResult;
import com.andrey.agent.model.TracerouteAgentResult;
import com.andrey.agent.service.entity.RabbitService;
import com.andrey.agent.service.impl.GeoServiceImpl;
import com.andrey.agent.service.impl.NormalizeUrlServiceImpl;
import com.andrey.agent.service.impl.TracerouteServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import java.io.IOException;
import java.net.URISyntaxException;

@Service
@RequiredArgsConstructor
public class TracerouteListener {
    private final RabbitService rabbitService;
    private final NormalizeUrlServiceImpl normalizeUrlService;
    private final TracerouteServiceImpl tracerouteService;
    private final GeoServiceImpl geoService;
    private final Agent agent;

    @RabbitListener(queues = "#{@tracerouteTaskQueue}")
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
            TracerouteResult tracerouteResult = tracerouteService.
                    traceroute(normalizeUrlService.normalizeHttpUrl(task.getUrl()).getHost());

            for (Hop hop : tracerouteResult.getHops()) {
                if (hop.getHosts() == null) {
                    continue;
                }
                for (Host host : hop.getHosts()) {
                    GeoRs geoRs = geoService.getGeo("/" + host.getIp());
                    if (geoRs.status().equals("fail")) {
                        continue;
                    }
                    host.setLocation(new Location(geoRs.country() + ", " + geoRs.city(), null, geoRs.lat(), geoRs.lon()));
                }
            }

            rabbitService.sendResult(new CheckResult(
                            agent,
                            new TracerouteAgentResult(
                                    tracerouteResult.getHops(),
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
        } catch (TracerouteException e) {
            rabbitService.sendResult(new IntermediateCheckResult(
                            agent,
                            new ProgressAgentResult(
                                    TaskStatus.FAILED,
                                    e.getMessage(),
                                    null
                            )
                    ), task.getId().toString()
            );
        } catch (RestClientException e) {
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
