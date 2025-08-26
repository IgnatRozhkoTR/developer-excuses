package com.epam.conference.excuses.config;

import lombok.RequiredArgsConstructor;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.util.concurrent.TimeUnit;

@Configuration
@RequiredArgsConstructor
public class RestTemplateConfig {
    
    private final ApiProperties apiProperties;
    
    @Bean
    public RestTemplate weatherApiRestTemplate(RestTemplateBuilder builder) {
        RestTemplate restTemplate = builder
            .rootUri(apiProperties.getWeather().getBaseUrl())
            .build();
        
        restTemplate.setRequestFactory(createRequestFactory(apiProperties.getWeather().getTimeoutSeconds()));
        return restTemplate;
    }
    
    @Bean
    public RestTemplate githubApiRestTemplate(RestTemplateBuilder builder) {
        RestTemplate restTemplate = builder
            .rootUri(apiProperties.getGithub().getBaseUrl())
            .build();
        
        restTemplate.setRequestFactory(createRequestFactory(apiProperties.getGithub().getTimeoutSeconds()));
        return restTemplate;
    }
    
    private HttpComponentsClientHttpRequestFactory createRequestFactory(int timeoutSeconds) {
        PoolingHttpClientConnectionManager connectionManager = new PoolingHttpClientConnectionManager();
        connectionManager.setMaxTotal(100);
        connectionManager.setDefaultMaxPerRoute(20);
        
        RequestConfig requestConfig = RequestConfig.custom()
            .setConnectionRequestTimeout(timeoutSeconds, TimeUnit.SECONDS)
            .setResponseTimeout(timeoutSeconds, TimeUnit.SECONDS)
            .build();
        
        CloseableHttpClient httpClient = HttpClients.custom()
            .setConnectionManager(connectionManager)
            .setDefaultRequestConfig(requestConfig)
            .build();
        
        return new HttpComponentsClientHttpRequestFactory(httpClient);
    }
}