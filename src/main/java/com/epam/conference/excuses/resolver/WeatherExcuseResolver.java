package com.epam.conference.excuses.resolver;

import com.epam.conference.excuses.client.WeatherClient;
import com.epam.conference.excuses.config.properties.WeatherProperties;
import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.dto.ExcuseResult;
import com.epam.conference.excuses.enums.ExcuseSource;
import com.epam.conference.excuses.enums.WeatherCondition;
import com.epam.conference.excuses.service.ExcusePoolService;
import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.*;

import static java.util.Comparator.comparingInt;

@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class WeatherExcuseResolver implements ExcuseResolver {

    private static final String KEY_SEPARATOR = "_";

    private final WeatherClient weatherClient;
    private final ExcusePoolService excusePoolService;
    private final WeatherProperties weatherProperties;

    @Override
    public ExcuseResult resolve(ExcuseContext context) {
        try {
            Map<String, WeatherCondition> locationWeather = fetchWeatherForAllLocations(weatherProperties.locations());
            Map<String, String> conditions = buildWeatherConditionsMap(locationWeather);

            return findWorstWeather(locationWeather)
                    .map(weather -> new ExcuseResult(generateExcuse(weather), conditions))
                    .orElseGet(() -> new ExcuseResult(null, conditions));

        } catch (Exception e) {
            log.error("Error resolving weather excuse", e);
            return new ExcuseResult(null, Collections.emptyMap());
        }
    }

    private Map<String, String> buildWeatherConditionsMap(Map<String, WeatherCondition> locationWeather) {
        Map<String, String> conditions = new HashMap<>();
        for (Map.Entry<String, WeatherCondition> entry : locationWeather.entrySet()) {
            String key = buildWeatherKey(entry);
            String value = entry.getValue()
                                .name();
            conditions.put(key, value);
        }
        return conditions;
    }

    private String buildWeatherKey(Map.Entry<String, WeatherCondition> entry) {
        return entry.getValue().getConditionName() + KEY_SEPARATOR + entry.getKey()
                                         .replace(" ", KEY_SEPARATOR);
    }

    private Map<String, WeatherCondition> fetchWeatherForAllLocations(List<String> validLocations) {
        Map<String, WeatherCondition> result = new HashMap<>();
        for (String location : validLocations) {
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

    private Optional<Map.Entry<String, WeatherCondition>> findWorstWeather(Map<String, WeatherCondition> locationWeather) {
        return locationWeather.entrySet()
                              .stream()
                              .max(comparingInt(e -> e.getValue().getSeverity()));
    }

    private @Nullable String generateExcuse(Map.Entry<String, WeatherCondition> weatherCondition) {
        var weather = weatherCondition.getValue();

        if (weather.isExtreme()) {
            var location = weatherCondition.getKey();
            return excusePoolService.getWeatherExcuse(weather)
                                    .formatted(location);
        }
        return null;
    }

    @Override
    public ExcuseSource getSource() {
        return ExcuseSource.WEATHER;
    }
}