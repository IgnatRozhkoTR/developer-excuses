package com.epam.conference.excuses.enums;

public enum TimeCondition implements Condition {
    FRIDAY_AFTERNOON,
    END_OF_WORKDAY;
    
    @Override
    public String getConditionName() {
        return "Time";
    }
}