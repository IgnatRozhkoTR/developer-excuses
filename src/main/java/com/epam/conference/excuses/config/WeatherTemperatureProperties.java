package com.epam.conference.excuses.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@ConfigurationProperties(prefix = "weather")
@Data
public class WeatherTemperatureProperties {
    
    private Map<String, Double> temperatures;
}