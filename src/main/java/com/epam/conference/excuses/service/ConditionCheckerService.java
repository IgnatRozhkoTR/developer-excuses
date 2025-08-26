package com.epam.conference.excuses.service;

import com.epam.conference.excuses.client.GitHubStatusClient;
import com.epam.conference.excuses.client.WeatherApiClient;
import com.epam.conference.excuses.model.CoffeeLevel;
import com.epam.conference.excuses.config.DatacenterProperties;
import com.epam.conference.excuses.config.SeverityProperties;
import com.epam.conference.excuses.config.TeamProperties;
import com.epam.conference.excuses.config.WeatherTemperatureProperties;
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
    private final TeamProperties teamProperties;
    private final WeatherTemperatureProperties weatherTemperatureProperties;
    private final SeverityProperties severityProperties;
    
    @Value("${app.weather.check-multiple-locations:true}")
    private boolean checkMultipleLocations;
    
    @Value("${app.weather.primary-location:Almaty}")
    private String primaryLocation;
    
    public ConditionContext gatherAllConditions() {
        try {
            WeatherCondition weather = getWeatherCondition();
            GitHubStatus githubStatus = getGitHubStatus();
            DayType dayType = getDayType();
            boolean endOfSprint = isEndOfSprint();
            double temperature = getTemperature();
            int teamSize = getTeamSize();
            CoffeeLevel coffeeLevel = getCoffeeLevel();
            
            ConditionContext context = ConditionContext.builder()
                .weather(weather)
                .githubStatus(githubStatus)
                .dayType(dayType)
                .isEndOfSprint(endOfSprint)
                .temperature(temperature)
                .teamSize(teamSize)
                .coffeeLevel(coffeeLevel)
                .build();
            
            return context;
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
    
    public boolean isEndOfSprint() {
        return false;
    }
    
    private double getTemperature() {
        try {
            WeatherCondition condition = weatherApiClient.getWeatherCondition(primaryLocation);
            
            double baseTemp = weatherTemperatureProperties.getTemperatures()
                    .getOrDefault(condition.getValue(), 22.0);
            
            double variation = randomService.nextDouble(-teamProperties.getTemperature().getVariation(), teamProperties.getTemperature().getVariation());
            return baseTemp + variation;
        } catch (Exception error) {
            return teamProperties.getTemperature().getDefaultValue();
        }
    }
    
    private int getTeamSize() {
        return randomService.nextInt(teamProperties.getDefaultSize() - 1, teamProperties.getDefaultSize() + 2);
    }
    
    private CoffeeLevel getCoffeeLevel() {
        CoffeeLevel[] levels = CoffeeLevel.values();
        return randomService.getRandomElement(levels);
    }
    
    public boolean hasAdverseConditions(ConditionContext context) {
        boolean hasAdverse = context.getWeather() != WeatherCondition.CLEAR ||
                             context.getGithubStatus() != GitHubStatus.OPERATIONAL ||
                             context.getDayType() != DayType.WEEKDAY ||
                             context.isEndOfSprint() ||
                             context.getCoffeeLevel() == CoffeeLevel.EMPTY;
        
        return hasAdverse;
    }
    
    public double calculateConditionSeverity(ConditionContext context) {
        double severity = 0.0;
        
        severity += severityProperties.getWeather()
                .getOrDefault(context.getWeather().getValue(), 0.0);
        
        severity += severityProperties.getGithub()
                .getOrDefault(context.getGithubStatus().getValue(), 0.0);
        
        severity += severityProperties.getTime()
                .getOrDefault(context.getDayType().getValue(), 0.0);
        
        if (context.isEndOfSprint()) {
            severity += severityProperties.getConditions().getOrDefault("end_of_sprint", 0.4);
        }
        
        if (context.getCoffeeLevel() == CoffeeLevel.EMPTY) {
            severity += severityProperties.getConditions().getOrDefault("coffee_empty", 0.5);
        }
        
        return Math.min(1.0, severity / 2.0);
    }
    
    private ConditionContext buildFallbackContext() {
        return ConditionContext.builder()
            .weather(WeatherCondition.CLEAR)
            .githubStatus(GitHubStatus.OPERATIONAL)
            .dayType(DayType.WEEKDAY)
            .isEndOfSprint(false)
            .temperature(teamProperties.getTemperature().getDefaultValue())
            .teamSize(teamProperties.getDefaultSize())
            .coffeeLevel(CoffeeLevel.NORMAL)
            .build();
    }
}