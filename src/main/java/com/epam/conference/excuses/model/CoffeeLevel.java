package com.epam.conference.excuses.model;

import com.fasterxml.jackson.annotation.JsonValue;

public enum CoffeeLevel {
    EMPTY("empty"),
    NORMAL("normal"),
    FULL("full");

    private final String value;

    CoffeeLevel(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    public static CoffeeLevel fromString(String value) {
        if (value == null) {
            return NORMAL;
        }
        
        for (CoffeeLevel level : values()) {
            if (level.value.equalsIgnoreCase(value.trim())) {
                return level;
            }
        }
        
        return NORMAL;
    }
}