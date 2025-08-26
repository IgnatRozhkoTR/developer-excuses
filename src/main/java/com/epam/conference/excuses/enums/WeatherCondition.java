package com.epam.conference.excuses.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum WeatherCondition implements Condition {
    CLEAR(800, 800),
    CLOUDY(801, 899),
    SNOW(600, 699),
    RAIN(300, 599),
    STORM(200, 299),
    EXTREME(900, 999);

    private final int minId;
    private final int maxId;

    public int getSeverity() {
        return ordinal();
    }

    public static WeatherCondition fromOpenWeatherMapId(Integer weatherId) {
        if (weatherId == null) {
            return CLEAR;
        }

        for (WeatherCondition condition : values()) {
            if (weatherId >= condition.minId && weatherId <= condition.maxId) {
                return condition;
            }
        }

        return CLEAR;
    }

    public boolean isExtreme() {
        return this == RAIN
                || this == SNOW
                || this == STORM
                || this == EXTREME;
    }
    
    @Override
    public String getConditionName() {
        return "Weather";
    }
}