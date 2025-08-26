package com.epam.conference.excuses.enums;

import java.util.Set;

public enum GitHubStatus implements Condition {
    OPERATIONAL(Set.of()),
    DEGRADED(Set.of("maintenance", "degraded_performance")),
    PARTIAL_OUTAGE(Set.of("minor", "partial_outage")),
    MAJOR_OUTAGE(Set.of("critical", "major", "major_outage"));

    private final Set<String> mappingKeys;

    GitHubStatus(Set<String> mappingKeys) {
        this.mappingKeys = mappingKeys;
    }


    public static GitHubStatus fromStatusString(String statusString) {
        if (statusString == null) {
            return OPERATIONAL;
        }
        
        String normalizedStatus = statusString.toLowerCase();
        
        for (GitHubStatus status : values()) {
            if (status.mappingKeys.contains(normalizedStatus)) {
                return status;
            }
        }
        
        return OPERATIONAL;
    }
    
    @Override
    public String getConditionName() {
        return "GitHub status";
    }
}