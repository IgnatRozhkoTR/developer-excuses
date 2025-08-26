package com.epam.conference.excuses.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "team")
@Data
public class TeamProperties {
    
    private int defaultSize;
    private TemperatureConfig temperature;
    
    @Data
    public static class TemperatureConfig {
        private double defaultValue;
        private double variation;
    }
}