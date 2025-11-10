package com.andrey.agent.service.impl;

import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URISyntaxException;

@Service
public class NormalizeUrlServiceImpl {
    public URI normalizeHttpUrl(String url) {
        try {
            if (url.startsWith("http://") || url.startsWith("https://")) {
                return new URI(url);
            }
            return new URI("https://" + url);
        } catch (URISyntaxException e) {
            e.printStackTrace();
        }
        return null;
    }
}
