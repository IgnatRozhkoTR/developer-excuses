package com.epam.conference.excuses.service;

import com.epam.conference.excuses.config.ExcusePoolProperties;
import com.epam.conference.excuses.model.DayType;
import com.epam.conference.excuses.model.ExcuseCategory;
import com.epam.conference.excuses.model.GitHubStatus;
import com.epam.conference.excuses.model.WeatherCondition;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import lombok.RequiredArgsConstructor;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExcusePoolService {
    
    private final RandomService randomService;
    private final ExcusePoolProperties excusePoolProperties;

    public String getRandomExcuse(ExcuseCategory category) {
        List<String> excuses = excusePoolProperties.getCategory()
                .get(category.getValue());
        return randomService.getRandomElement(excuses);
    }
    
    public String getWeatherExcuse(WeatherCondition condition) {
        List<String> excuses = excusePoolProperties.getWeather()
                .get(condition.getValue());
        return randomService.getRandomElement(excuses);
    }
    
    public String getGitHubExcuse(GitHubStatus status) {
        List<String> excuses = excusePoolProperties.getGithub()
                .get(status.getValue());
        return randomService.getRandomElement(excuses);
    }
    
    public String getTimeBasedExcuse(DayType dayType) {
        List<String> excuses = excusePoolProperties.getTime()
                .get(dayType.getValue());
        return randomService.getRandomElement(excuses);
    }
    
}