package com.epam.conference.excuses.model;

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
}