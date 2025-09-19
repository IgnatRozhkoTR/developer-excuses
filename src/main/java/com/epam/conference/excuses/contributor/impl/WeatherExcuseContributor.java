package com.epam.conference.excuses.contributor.impl;

import com.epam.conference.excuses.client.WeatherClient;
import com.epam.conference.excuses.config.properties.WeatherProperties;
import com.epam.conference.excuses.config.properties.ExcuseProcessingProperties;
import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.contributor.BaseExcuseContributor;
import com.epam.conference.excuses.enums.ExcuseCategory;
import com.epam.conference.excuses.enums.ExcuseSource;
import com.epam.conference.excuses.enums.WeatherCondition;
import com.epam.conference.excuses.service.ExcusePoolService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Component
@Order(10)
@RequiredArgsConstructor
public class WeatherExcuseContributor extends BaseExcuseContributor {

    private final WeatherClient weatherClient;
    private final ExcusePoolService excusePoolService;
    private final WeatherProperties weatherProperties;
    private final ExcuseProcessingProperties processingProperties;

    @Override
    public Set<ExcuseCategory> getSupportedCategories() {
        return Set.of(ExcuseCategory.DEPLOYMENT, ExcuseCategory.BUG);
    }

    @Override
    public void contribute(ExcuseContext context) {
        try {
            Map<String, WeatherCondition> locationWeather = fetchWeatherForAllLocations();
            Map<String, String> conditions = buildConditionsMap(locationWeather);
            generateExcuseIfExtreme(context, locationWeather);
            context.addConditions(conditions);
        } catch (Exception e) {
            log.error("Error resolving weather excuse", e);
        }
    }

    private Map<String, WeatherCondition> fetchWeatherForAllLocations() {
        Map<String, WeatherCondition> weatherMap = new HashMap<>();
        List<String> locations = weatherProperties.locations();

        for (String location : locations) {
            WeatherCondition condition = fetchWeatherForLocation(location);
            weatherMap.put(location, condition);
        }

        return weatherMap;
    }

    private WeatherCondition fetchWeatherForLocation(String location) {
        try {
            return weatherClient.getWeatherCondition(location);
        } catch (Exception e) {
            log.warn("Failed to get weather for location {}: {}", location, e.getMessage());
            return WeatherCondition.CLEAR;
        }
    }

    private Map<String, String> buildConditionsMap(Map<String, WeatherCondition> locationWeather) {
        Map<String, String> conditions = new HashMap<>();
        for (Map.Entry<String, WeatherCondition> entry : locationWeather.entrySet()) {
            String key = buildConditionKey(entry);
            String value = entry.getValue().name();
            conditions.put(key, value);
        }
        return conditions;
    }

    private String buildConditionKey(Map.Entry<String, WeatherCondition> entry) {
        return entry.getValue().getConditionName() + processingProperties.keySeparator() + entry.getKey().replace(" ", processingProperties.keySeparator());
    }

    private void generateExcuseIfExtreme(ExcuseContext context, Map<String, WeatherCondition> locationWeather) {
        Map.Entry<String, WeatherCondition> worstWeather = findWorstWeatherLocation(locationWeather);

        if (worstWeather != null) {
            WeatherCondition weather = worstWeather.getValue();
            if (weather.isExtreme()) {
                String location = worstWeather.getKey();
                String excuse = excusePoolService.getWeatherExcuse(weather).formatted(location);
                ExcuseCategory category = context.getRequestedCategory();
                boolean isRelevant = category == ExcuseCategory.DEPLOYMENT || category == ExcuseCategory.BUG;
                context.addExcuse(excuse, ExcuseSource.WEATHER, isRelevant);
            }
        }
    }

    private Map.Entry<String, WeatherCondition> findWorstWeatherLocation(Map<String, WeatherCondition> locationWeather) {
        Map.Entry<String, WeatherCondition> worstWeather = null;
        int maxSeverity = -1;

        for (Map.Entry<String, WeatherCondition> entry : locationWeather.entrySet()) {
            int severity = entry.getValue().getSeverity();
            if (severity > maxSeverity) {
                maxSeverity = severity;
                worstWeather = entry;
            }
        }

        return worstWeather;
    }
}