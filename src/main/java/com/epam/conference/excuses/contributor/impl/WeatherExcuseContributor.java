package com.epam.conference.excuses.contributor.impl;

import com.epam.conference.excuses.client.WeatherClient;
import com.epam.conference.excuses.config.properties.WeatherProperties;
import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.contributor.ExcuseContributor;
import com.epam.conference.excuses.enums.ExcuseCategory;
import com.epam.conference.excuses.enums.ExcuseSource;
import com.epam.conference.excuses.enums.WeatherCondition;
import com.epam.conference.excuses.service.ExcusePoolService;
import com.epam.conference.excuses.service.RandomService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.*;

@Slf4j
@Component
@Order(10)
@RequiredArgsConstructor
public class WeatherExcuseContributor implements ExcuseContributor {

    private final WeatherClient weatherClient;
    private final ExcusePoolService excusePoolService;
    private final WeatherProperties weatherProperties;

    private static final String KEY_SEPARATOR = "_";

    @Override
    public void contribute(ExcuseContext context) {
        try {
            List<String> locations = weatherProperties.locations();
            Map<String, WeatherCondition> locationWeather = fetchWeatherForAllLocations(locations);
            
            Map<String, String> conditions = buildWeatherConditionsMap(locationWeather);
            context.addConditions(conditions);
            
            Optional<Map.Entry<String, WeatherCondition>> worstWeather = findWorstWeather(locationWeather);
            if (worstWeather.isPresent()) {
                String excuse = generateWeatherExcuse(worstWeather.get());
                if (excuse != null) {
                    ExcuseCategory category = context.getRequestedCategory();
                    boolean isRelevant = getSupportedCategories().contains(category);
                    context.addExcuse(excuse, ExcuseSource.WEATHER, isRelevant);
                }
            }
            
        } catch (Exception e) {
            log.error("Error resolving weather excuse", e);
        }
    }

    @Override
    public Set<ExcuseCategory> getSupportedCategories() {
        return Set.of(ExcuseCategory.DEPLOYMENT, ExcuseCategory.BUG);
    }

    private Map<String, WeatherCondition> fetchWeatherForAllLocations(List<String> locations) {
        Map<String, WeatherCondition> result = new HashMap<>();
        for (String location : locations) {
            WeatherCondition condition = fetchWeatherForLocation(location);
            result.put(location, condition);
        }
        return result;
    }

    private WeatherCondition fetchWeatherForLocation(String location) {
        try {
            return weatherClient.getWeatherCondition(location);
        } catch (Exception e) {
            log.warn("Failed to get weather for location {}: {}", location, e.getMessage());
            return WeatherCondition.CLEAR;
        }
    }

    private Map<String, String> buildWeatherConditionsMap(Map<String, WeatherCondition> locationWeather) {
        Map<String, String> conditions = new HashMap<>();
        for (Map.Entry<String, WeatherCondition> entry : locationWeather.entrySet()) {
            String key = buildWeatherKey(entry);
            String value = entry.getValue().name();
            conditions.put(key, value);
        }
        return conditions;
    }

    private String buildWeatherKey(Map.Entry<String, WeatherCondition> entry) {
        return entry.getValue().getConditionName() + KEY_SEPARATOR + entry.getKey().replace(" ", KEY_SEPARATOR);
    }

    private Optional<Map.Entry<String, WeatherCondition>> findWorstWeather(Map<String, WeatherCondition> locationWeather) {
        return locationWeather.entrySet()
                .stream()
                .max(Comparator.comparingInt(e -> e.getValue().getSeverity()));
    }

    private String generateWeatherExcuse(Map.Entry<String, WeatherCondition> weatherCondition) {
        WeatherCondition weather = weatherCondition.getValue();
        
        if (weather.isExtreme()) {
            String location = weatherCondition.getKey();
            return excusePoolService.getWeatherExcuse(weather).formatted(location);
        }
        return null;
    }
}