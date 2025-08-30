package com.epam.conference.excuses.service.impl;

import com.epam.conference.excuses.config.properties.ExcusePoolProperties;
import com.epam.conference.excuses.enums.DataCenterStatus;
import com.epam.conference.excuses.enums.ExcuseCategory;
import com.epam.conference.excuses.enums.GitHubStatus;
import com.epam.conference.excuses.enums.SolarActivityLevel;
import com.epam.conference.excuses.enums.TimeCondition;
import com.epam.conference.excuses.enums.WeatherCondition;
import com.epam.conference.excuses.service.ExcusePoolService;
import com.epam.conference.excuses.service.RandomService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExcusePoolServiceImpl implements ExcusePoolService {
    
    private final RandomService randomService;
    private final ExcusePoolProperties excusePoolProperties;

    @Override
    public String getRandomExcuse(ExcuseCategory category) {
        List<String> excuses = excusePoolProperties.getByCategory(category);
        return randomService.getRandomElement(excuses);
    }
    
    @Override
    public String getWeatherExcuse(WeatherCondition condition) {
        List<String> excuses = excusePoolProperties.getByWeather(condition);
        return randomService.getRandomElement(excuses);
    }
    
    @Override
    public String getGitHubExcuse(GitHubStatus status) {
        List<String> excuses = excusePoolProperties.getByGitHub(status);
        return randomService.getRandomElement(excuses);
    }

    @Override
    public String getTimeExcuse(TimeCondition condition) {
        List<String> excuses = excusePoolProperties.getByTime(condition);
        return randomService.getRandomElement(excuses);
    }

    @Override
    public String getSolarExcuse(SolarActivityLevel level) {
        List<String> excuses = excusePoolProperties.getBySolar(level);
        return randomService.getRandomElement(excuses);
    }

    @Override
    public String getDataCenterExcuse(DataCenterStatus status) {
        List<String> excuses = excusePoolProperties.getByDataCenter(status);
        return randomService.getRandomElement(excuses);
    }
    
}