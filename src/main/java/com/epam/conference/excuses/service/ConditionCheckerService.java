package com.epam.conference.excuses.service;

import com.epam.conference.excuses.client.GitHubStatusClient;
import com.epam.conference.excuses.client.WeatherApiClient;
import com.epam.conference.excuses.model.CoffeeLevel;
import com.epam.conference.excuses.config.DatacenterProperties;
import com.epam.conference.excuses.dto.ConditionContext;
import com.epam.conference.excuses.model.DayType;
import com.epam.conference.excuses.model.GitHubStatus;
import com.epam.conference.excuses.model.WeatherCondition;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConditionCheckerService {
    
    private final WeatherApiClient weatherApiClient;
    private final GitHubStatusClient gitHubStatusClient;
    private final TimeBasedExcuseService timeBasedExcuseService;
    private final RandomService randomService;
    private final DatacenterProperties datacenterProperties;
    
    @Value("${app.weather.check-multiple-locations:true}")
    private boolean checkMultipleLocations;
    
    @Value("${app.weather.primary-location:Almaty}")
    private String primaryLocation;
    
    public ConditionContext gatherAllConditions() {
        try {
            WeatherCondition weather = getWeatherCondition();
            GitHubStatus githubStatus = getGitHubStatus();
            DayType dayType = getDayType();
            CoffeeLevel coffeeLevel = getCoffeeLevel();
            
            return ConditionContext.builder()
                .weather(weather)
                .githubStatus(githubStatus)
                .dayType(dayType)
                .coffeeLevel(coffeeLevel)
                .build();
        } catch (Exception error) {
            log.error("Error gathering conditions", error);
            return buildFallbackContext();
        }
    }
    
    public WeatherCondition getWeatherCondition() {
        if (checkMultipleLocations) {
            return getWorstWeatherFromMultipleLocations();
        }
        
        return weatherApiClient.getWeatherCondition(primaryLocation);
    }
    
    private WeatherCondition getWorstWeatherFromMultipleLocations() {
        List<WeatherCondition> conditions = new ArrayList<>();
        
        for (DatacenterProperties.Location location : datacenterProperties.getLocations()) {
            try {
                WeatherCondition condition = weatherApiClient.getWeatherCondition(location.getCity());
                conditions.add(condition);
            } catch (Exception error) {
                conditions.add(WeatherCondition.CLEAR);
            }
        }
        
        return selectWorstWeatherCondition(conditions);
    }
    
    private WeatherCondition selectWorstWeatherCondition(List<WeatherCondition> conditions) {
        if (conditions.isEmpty()) {
            return WeatherCondition.CLEAR;
        }
        
        for (WeatherCondition priority : Arrays.asList(
            WeatherCondition.EXTREME,
            WeatherCondition.STORM,
            WeatherCondition.SNOW,
            WeatherCondition.RAIN,
            WeatherCondition.CLOUDY,
            WeatherCondition.CLEAR
        )) {
            if (conditions.contains(priority)) {
                return priority;
            }
        }
        
        return WeatherCondition.CLEAR;
    }
    
    public GitHubStatus getGitHubStatus() {
        return gitHubStatusClient.getGitHubStatus();
    }
    
    public DayType getDayType() {
        return timeBasedExcuseService.determineDayType();
    }
    
    
    
    private CoffeeLevel getCoffeeLevel() {
        CoffeeLevel[] levels = CoffeeLevel.values();
        return randomService.getRandomElement(levels);
    }
    
    
    private ConditionContext buildFallbackContext() {
        return ConditionContext.builder()
            .weather(WeatherCondition.CLEAR)
            .githubStatus(GitHubStatus.OPERATIONAL)
            .dayType(DayType.WEEKDAY)
            .coffeeLevel(CoffeeLevel.NORMAL)
            .build();
    }
}