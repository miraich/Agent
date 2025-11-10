package com.andrey.agent.config;

import com.andrey.agent.model.Agent;
import com.andrey.agent.model.Location;
import com.andrey.agent.service.impl.GeoServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.UUID;

@Configuration
@RequiredArgsConstructor
public class AgentConfig {
    public static final String AGENT_ID = UUID.randomUUID().toString();

    private final GeoServiceImpl geoService;

    @Bean
    public Agent agent() {
        return new Agent(AGENT_ID, new Location(
                geoService.getGeo().country() + ", " + geoService.getGeo().city(),
                geoService.getGeo().query(),
                geoService.getGeo().lat(),
                geoService.getGeo().lon()
        ));
    }
}
