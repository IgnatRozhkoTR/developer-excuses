package com.epam.conference.excuses.enums;

public enum DataCenterStatus implements Condition {
    OPERATIONAL,
    DEGRADED,
    PARTIAL_OUTAGE,
    MAJOR_OUTAGE;
    
    public static DataCenterStatus fromSeverity(String severity) {
        if (severity == null) {
            return OPERATIONAL;
        }
        
        switch (severity.toLowerCase()) {
            case "low":
                return DEGRADED;
            case "medium":
                return PARTIAL_OUTAGE;
            case "high":
            case "critical":
                return MAJOR_OUTAGE;
            default:
                return OPERATIONAL;
        }
    }
    
    public boolean hasIssues() {
        return this != OPERATIONAL;
    }
    
    @Override
    public String getConditionName() {
        return "DataCenter Status";
    }
}