package com.epam.conference.excuses.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@ConfigurationProperties(prefix = "excuse.severity")
@Data
public class SeverityProperties {
    
    private Map<String, Double> weather;
    private Map<String, Double> github;
    private Map<String, Double> time;
    private Map<String, Double> conditions;
}