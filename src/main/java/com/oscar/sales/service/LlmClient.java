package com.oscar.sales.service;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
public class LlmClient {
    private final RestTemplate restTemplate = new RestTemplate();

    public <T> T callLlm(String url, Map<String, Object> body, HttpHeaders headers, Class<T> responseType) {
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
        return restTemplate.postForObject(url, entity, responseType);
    }
}

