package com.andrey.agent.service.impl;

import com.andrey.agent.dto.GeoRs;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class GeoServiceImpl {
    private static final String GET_API = "http://ip-api.com/json/";
    private final RestTemplate restTemplate;

    public GeoRs getGeo() {
        try {
            ResponseEntity<GeoRs> response = restTemplate.getForEntity(GET_API, GeoRs.class);
            return response.getBody();
        } catch (RestClientException e) {
            e.printStackTrace();
        }
        return null;
    }

    public GeoRs getGeo(String ip) throws RestClientException {
        ResponseEntity<GeoRs> response = restTemplate.getForEntity(GET_API + ip, GeoRs.class);
        return response.getBody();
    }
}
