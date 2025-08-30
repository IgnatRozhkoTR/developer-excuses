package com.epam.conference.excuses.config;

import com.epam.conference.excuses.config.properties.ApiProperties;
import com.epam.conference.excuses.config.properties.GenAIProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestTemplate;

@Configuration
@RequiredArgsConstructor
public class RestTemplateConfig {
    
    private final ApiProperties apiProperties;
    private final GenAIProperties genAIProperties;
    
    @Bean
    public RestTemplate weatherApiRestTemplate(RestTemplateBuilder builder) {
        return builder
            .rootUri(apiProperties.weather().baseUrl())
            .setConnectTimeout(java.time.Duration.ofSeconds(apiProperties.weather().timeoutSeconds()))
            .setReadTimeout(java.time.Duration.ofSeconds(apiProperties.weather().timeoutSeconds()))
            .build();
    }
    
    @Bean
    public RestTemplate githubApiRestTemplate(RestTemplateBuilder builder) {
        return builder
            .rootUri(apiProperties.github().baseUrl())
            .setConnectTimeout(java.time.Duration.ofSeconds(apiProperties.github().timeoutSeconds()))
            .setReadTimeout(java.time.Duration.ofSeconds(apiProperties.github().timeoutSeconds()))
            .build();
    }
    
    @Bean
    public RestTemplate googleCloudApiRestTemplate(RestTemplateBuilder builder) {
        return builder
            .rootUri(apiProperties.googleCloud().baseUrl())
            .setConnectTimeout(java.time.Duration.ofSeconds(apiProperties.googleCloud().timeoutSeconds()))
            .setReadTimeout(java.time.Duration.ofSeconds(apiProperties.googleCloud().timeoutSeconds()))
            .build();
    }
    
    @Bean
    public RestTemplate solarApiRestTemplate(RestTemplateBuilder builder) {
        return builder
            .rootUri(apiProperties.solar().baseUrl())
            .setConnectTimeout(java.time.Duration.ofSeconds(apiProperties.solar().timeoutSeconds()))
            .setReadTimeout(java.time.Duration.ofSeconds(apiProperties.solar().timeoutSeconds()))
            .build();
    }
    
    @Bean
    public RestTemplate genAIRestTemplate(RestTemplateBuilder builder) {
        return builder
            .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + genAIProperties.api().apiKey())
            .defaultHeader(HttpHeaders.CONTENT_TYPE, "application/json")
            .setConnectTimeout(java.time.Duration.ofSeconds(30))
            .setReadTimeout(java.time.Duration.ofSeconds(60))
            .build();
    }
}