package com.epam.conference.excuses.model;

import com.fasterxml.jackson.annotation.JsonValue;

public enum WeatherCondition {
    CLEAR("clear", 800, 800),
    CLOUDY("cloudy", 801, 899),
    RAIN("rain", 300, 599),
    SNOW("snow", 600, 699),
    STORM("storm", 200, 299),
    EXTREME("extreme", 900, 999);

    private final String value;
    private final int minId;
    private final int maxId;

    WeatherCondition(String value, int minId, int maxId) {
        this.value = value;
        this.minId = minId;
        this.maxId = maxId;
    }

    @JsonValue
    public String getValue() {
        return value;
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
}