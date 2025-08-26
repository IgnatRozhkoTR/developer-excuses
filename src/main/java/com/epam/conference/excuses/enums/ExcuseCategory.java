package com.epam.conference.excuses.enums;


public enum ExcuseCategory implements Condition {
    DEPLOYMENT,
    BUG,
    DEADLINE,
    MEETING,
    GENERAL;
    
    @Override
    public String getConditionName() {
        return "Category";
    }
}