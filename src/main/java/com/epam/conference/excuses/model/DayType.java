package com.epam.conference.excuses.model;

import com.fasterxml.jackson.annotation.JsonValue;

public enum DayType {
    WEEKDAY("weekday"),
    FRIDAY_AFTERNOON("friday_afternoon"),
    WEEKEND("weekend"),
    HOLIDAY("holiday");

    private final String value;

    DayType(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}