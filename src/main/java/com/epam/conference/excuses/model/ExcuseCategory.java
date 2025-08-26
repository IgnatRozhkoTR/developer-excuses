package com.epam.conference.excuses.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum ExcuseCategory {
    DEPLOYMENT("deployment"),
    BUG("bug"),
    DEADLINE("deadline"),
    MEETING("meeting"),
    GENERAL("general");

    private final String value;

    ExcuseCategory(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static ExcuseCategory fromValue(String value) {
        if (value == null) return null;
        for (ExcuseCategory category : ExcuseCategory.values()) {
            if (category.value.equalsIgnoreCase(value)) {
                return category;
            }
        }
        throw new IllegalArgumentException("Unknown category: " + value);
    }
}