package com.epam.conference.excuses.service.impl;

import com.epam.conference.excuses.client.WeatherClient;
import com.epam.conference.excuses.client.GitHubClient;
import com.epam.conference.excuses.config.properties.WeatherProperties;
import com.epam.conference.excuses.config.properties.ExcusePoolProperties;
import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.dto.ExcuseResponse;
import com.epam.conference.excuses.dto.ExcuseResult;
import com.epam.conference.excuses.enums.*;
import com.epam.conference.excuses.service.ExcuseService;
import com.epam.conference.excuses.service.ExcuseContextService;
import com.epam.conference.excuses.service.ExcusePoolService;
import com.epam.conference.excuses.service.TimeBasedExcuseService;
import com.epam.conference.excuses.service.RandomService;
import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

import static java.util.Comparator.comparingInt;
import static com.epam.conference.excuses.enums.GitHubStatus.OPERATIONAL;
import static com.epam.conference.excuses.enums.TimeCondition.END_OF_WORKDAY;
import static com.epam.conference.excuses.enums.TimeCondition.FRIDAY_AFTERNOON;
import static com.epam.conference.excuses.enums.CoffeeLevel.EMPTY;
import static java.util.Collections.emptyMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExcuseServiceImpl implements ExcuseService {
    
    private final WeatherClient weatherClient;
    private final GitHubClient gitHubClient;
    private final TimeBasedExcuseService timeService;
    private final RandomService randomService;
    private final ExcusePoolService poolService;
    private final ExcuseContextService contextService;
    private final WeatherProperties weatherProps;
    private final ExcusePoolProperties poolProps;
    
    private static final String KEY_SEPARATOR = "_";
    
    @Override
    public ExcuseResponse generateExcuse(ExcuseCategory requestedCategory) {
        ExcuseContext context = new ExcuseContext();
        context.setRequestedCategory(requestedCategory);
        
        processDefaultExcuses(context);
        processWeatherExcuses(context);
        processTimeBasedExcuses(context);
        processGitHubExcuses(context);
        processCoffeeExcuses(context);

        return contextService.buildResponse(context);
    }
    
    private void processWeatherExcuses(ExcuseContext context) {
        try {
            Map<String, WeatherCondition> weatherMap = new HashMap<>();
            List<String> locations = weatherProps.locations();
            
            // Fetch weather for all locations
            for (String location : locations) {
                WeatherCondition condition = null;
                try {
                    condition = weatherClient.getWeatherCondition(location);
                } catch (Exception e) {
                    log.warn("Failed to get weather for location {}: {}", location, e.getMessage());
                    condition = WeatherCondition.CLEAR;
                }
                weatherMap.put(location, condition);
            }
            
            // Build conditions map
            Map<String, String> conditions = new HashMap<>();
            for (Map.Entry<String, WeatherCondition> entry : weatherMap.entrySet()) {
                String key = entry.getValue().getConditionName() + KEY_SEPARATOR + entry.getKey().replace(" ", KEY_SEPARATOR);
                String value = entry.getValue().name();
                conditions.put(key, value);
            }
            
            // Find location with worst weather
            Map.Entry<String, WeatherCondition> worstWeather = null;
            int maxSeverity = -1;
            for (Map.Entry<String, WeatherCondition> entry : weatherMap.entrySet()) {
                int severity = entry.getValue().getSeverity();
                if (severity > maxSeverity) {
                    maxSeverity = severity;
                    worstWeather = entry;
                }
            }
            
            if (worstWeather != null) {
                WeatherCondition weather = worstWeather.getValue();
                if (weather.isExtreme()) {
                    String location = worstWeather.getKey();
                    String excuse = poolService.getWeatherExcuse(weather).formatted(location);
                    ExcuseCategory category = context.getRequestedCategory();
                    boolean isRelevant = category == ExcuseCategory.DEPLOYMENT || category == ExcuseCategory.BUG;
                    context.addExcuse(excuse, ExcuseSource.WEATHER, isRelevant);
                }
            }
            context.addConditions(conditions);
            
        } catch (Exception e) {
            log.error("Error resolving weather excuse", e);
        }
    }
    
    // Helper methods for future use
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

    private @Nullable String generateWeatherExcuse(Map.Entry<String, WeatherCondition> weatherCondition) {
        var weather = weatherCondition.getValue();

        if (weather.isExtreme()) {
            var location = weatherCondition.getKey();
            return poolService.getWeatherExcuse(weather).formatted(location);
        }
        return null;
    }
    
    private void processGitHubExcuses(ExcuseContext context) {
        try {
            GitHubStatus githubStatus = determineGitHubStatus();
            Map<String, String> conditions = Map.of(githubStatus.getConditionName(), githubStatus.name());
            String excuse = generateGitHubExcuse(githubStatus);
            
            ExcuseResult result = new ExcuseResult(excuse, conditions);
            if (result.hasExcuse()) {
                ExcuseCategory category = context.getRequestedCategory();
                boolean isRelevant = category == ExcuseCategory.DEPLOYMENT || category == ExcuseCategory.BUG;
                context.addExcuse(result.excuse(), ExcuseSource.GITHUB, isRelevant);
            }
            context.addConditions(result.conditions());
        } catch (Exception e) {
            log.error("Error resolving GitHub excuse", e);
            Map<String, String> conditions = Map.of(OPERATIONAL.getConditionName(), OPERATIONAL.name());
            ExcuseResult result = new ExcuseResult(null, conditions);
            context.addConditions(result.conditions());
        }
    }
    
    private GitHubStatus determineGitHubStatus() {
        return gitHubClient.getGitHubStatus();
    }
    
    private String generateGitHubExcuse(GitHubStatus githubStatus) {
        if (githubStatus != OPERATIONAL) {
            return poolService.getGitHubExcuse(githubStatus);
        }
        return null;
    }
    
    private void processTimeBasedExcuses(ExcuseContext context) {
        try {
            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            java.time.DayOfWeek dayOfWeek = now.getDayOfWeek();
            
            String excuse = null;
            Map<String, String> conditions = new HashMap<>();
            
            // Check if it's weekend (Saturday or Sunday)
            boolean isWeekend = dayOfWeek == java.time.DayOfWeek.SATURDAY || 
                               dayOfWeek == java.time.DayOfWeek.SUNDAY;
            
            // Only apply workday time rules on weekdays (Monday through Friday)
            if (!isWeekend) {
                boolean isFriday = dayOfWeek == java.time.DayOfWeek.FRIDAY;
                boolean isAfternoon = now.getHour() >= 12;
                boolean isEndOfWorkday = now.getHour() >= 16;
                
                if (isFriday && isAfternoon) {
                    // Friday afternoon condition
                    TimeCondition condition = FRIDAY_AFTERNOON;
                    conditions.put(condition.getConditionName(), condition.name());
                    excuse = poolService.getTimeExcuse(condition);
                } else if (isEndOfWorkday) {
                    // End of workday condition
                    TimeCondition condition = END_OF_WORKDAY;
                    conditions.put(condition.getConditionName(), condition.name());
                    excuse = poolService.getTimeExcuse(condition);
                }
            }
            
            if (excuse != null) {
                ExcuseCategory category = context.getRequestedCategory();
                boolean isRelevant = category == ExcuseCategory.DEPLOYMENT || category == ExcuseCategory.DEADLINE;
                context.addExcuse(excuse, ExcuseSource.TIME_BASED, isRelevant);
            }
            context.addConditions(conditions);
            
        } catch (Exception e) {
            log.error("Error resolving time-based excuse", e);
        }
    }

    private ExcuseResult resolveTimeCondition(TimeCondition condition) {
        Map<String, String> conditions = new HashMap<>();
        String excuse = poolService.getTimeExcuse(condition);
        conditions.put(condition.getConditionName(), condition.name());
        return new ExcuseResult(excuse, conditions);
    }
    
    private void processCoffeeExcuses(ExcuseContext context) {
        try {
            // Select random coffee level
            Random random = new Random();
            CoffeeLevel[] levels = CoffeeLevel.values();
            CoffeeLevel coffeeLevel = levels[random.nextInt(levels.length)];
            
            Map<String, String> conditions = new HashMap<>();
            conditions.put(coffeeLevel.getConditionName(), coffeeLevel.name());
            
            String excuse = null;
            if (coffeeLevel == EMPTY || coffeeLevel == CoffeeLevel.FULL) {
                List<String> excuseList = poolProps.getByCoffee(coffeeLevel);
                if (!excuseList.isEmpty()) {
                    // Pick random excuse from list
                    Random rand = new Random();
                    excuse = excuseList.get(rand.nextInt(excuseList.size()));
                }
            }
            
            if (excuse != null) {
                ExcuseCategory category = context.getRequestedCategory();
                boolean isRelevant = category == ExcuseCategory.BUG || 
                                   category == ExcuseCategory.DEADLINE || 
                                   category == ExcuseCategory.MEETING;
                context.addExcuse(excuse, ExcuseSource.COFFEE, isRelevant);
            }
            context.addConditions(conditions);
            
        } catch (Exception e) {
            log.error("Error resolving coffee excuse", e);
            Map<String, String> emptyConditions = Collections.emptyMap();
            context.addConditions(emptyConditions);
        }
    }
    
    private CoffeeLevel determineCoffeeLevel() {
        return randomService.getRandomElement(CoffeeLevel.values());
    }
    
    private String generateCoffeeExcuse(CoffeeLevel coffeeLevel) {
        if (coffeeLevel == EMPTY || coffeeLevel == CoffeeLevel.FULL) {
            List<String> excuses = poolProps.getByCoffee(coffeeLevel);
            return randomService.getRandomElement(excuses);
        }
        return null;
    }
    
    private void processDefaultExcuses(ExcuseContext context) {
        try {
            ExcuseCategory category = context.getRequestedCategory() != null 
                ? context.getRequestedCategory() 
                : ExcuseCategory.GENERAL;
            
            String excuse = generateDefaultExcuse(category);
            Map<String, String> conditions = Collections.emptyMap();
            
            ExcuseResult result = new ExcuseResult(excuse, conditions);
            if (result.hasExcuse()) {
                context.addExcuse(result.excuse(), ExcuseSource.DEFAULT, true);
            }
            context.addConditions(result.conditions());
        } catch (Exception e) {
            log.error("Error resolving default excuse", e);
            ExcuseResult result = new ExcuseResult(null, Collections.emptyMap());
            context.addConditions(result.conditions());
        }
    }
    
    private String generateDefaultExcuse(ExcuseCategory category) {
        // Default to GENERAL category if not specified
        if (category == null) {
            category = ExcuseCategory.GENERAL;
        }
        return poolService.getRandomExcuse(category);
    }
    
    // Utility methods
    private boolean isWeatherSevere(WeatherCondition condition) {
        return condition.getSeverity() > 3; // Severity threshold
    }
    
    private String formatConditionKey(String prefix, String location) {
        // Format condition key
        return prefix + KEY_SEPARATOR + location.replace(" ", KEY_SEPARATOR);
    }
}