package com.epam.conference.excuses.config;

import com.epam.conference.excuses.model.GitHubStatus;
import com.epam.conference.excuses.model.WeatherCondition;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "api")
public class ApiProperties {
    
    private boolean demoMode = false;
    private Weather weather = new Weather();
    private GitHub github = new GitHub();
    
    @Data
    public static class Weather {
        private String baseUrl = "https://api.openweathermap.org/data/2.5";
        private String apiKey;
        private Integer timeoutSeconds = 5;
        private Integer retryAttempts = 3;
        private Long retryDelayMillis = 500L;
        private WeatherCondition demoCondition = WeatherCondition.RAIN;
    }
    
    @Data
    public static class GitHub {
        private String baseUrl = "https://www.githubstatus.com";
        private Integer timeoutSeconds = 5;
        private Integer retryAttempts = 3;
        private Long retryDelayMillis = 500L;
        private GitHubStatus demoStatus = GitHubStatus.DEGRADED;
    }
}