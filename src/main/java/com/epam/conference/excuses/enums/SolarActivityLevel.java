package com.epam.conference.excuses.enums;

public enum SolarActivityLevel implements Condition {
    QUIET,
    MINOR_STORM,
    MAJOR_STORM,
    SEVERE_STORM;
    
    public static SolarActivityLevel fromKIndex(double kIndex) {
        if (kIndex < 4) {
            return QUIET;
        } else if (kIndex < 6) {
            return MINOR_STORM;
        } else if (kIndex < 8) {
            return MAJOR_STORM;
        } else {
            return SEVERE_STORM;
        }
    }
    
    public boolean isActive() {
        return this != QUIET;
    }
    
    @Override
    public String getConditionName() {
        return "Solar Activity";
    }
}