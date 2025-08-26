package com.epam.conference.excuses.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "weather")
public record WeatherProperties(
    List<String> locations
) {
}