package com.epam.conference.excuses.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "api")
public record ApiProperties(
    boolean demoMode,
    Weather weather,
    GitHub github,
    GoogleCloud googleCloud,
    Solar solar
) {

    public record Weather(
        String baseUrl,
        String apiKey,
        Integer timeoutSeconds,
        Integer retryAttempts,
        Long retryDelayMillis
    ) {}
    
    public record GitHub(
        String baseUrl,
        Integer timeoutSeconds,
        Integer retryAttempts,
        Long retryDelayMillis
    ) {}
    
    public record GoogleCloud(
        String baseUrl,
        Integer timeoutSeconds,
        Integer retryAttempts,
        Long retryDelayMillis
    ) {}
    
    public record Solar(
        String baseUrl,
        Integer timeoutSeconds,
        Integer retryAttempts,
        Long retryDelayMillis
    ) {}
}