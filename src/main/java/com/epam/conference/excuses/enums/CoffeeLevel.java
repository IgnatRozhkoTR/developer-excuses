package com.epam.conference.excuses.enums;


public enum CoffeeLevel implements Condition {
    EMPTY,
    NORMAL,
    FULL;
    
    @Override
    public String getConditionName() {
        return "Coffee Level";
    }
}