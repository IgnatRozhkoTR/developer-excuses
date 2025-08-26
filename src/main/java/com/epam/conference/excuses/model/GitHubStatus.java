package com.epam.conference.excuses.model;

import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Set;

public enum GitHubStatus {
    OPERATIONAL("operational", Set.of()),
    DEGRADED("degraded", Set.of("maintenance", "degraded_performance")),
    PARTIAL_OUTAGE("partial_outage", Set.of("minor", "partial_outage")),
    MAJOR_OUTAGE("major_outage", Set.of("critical", "major", "major_outage"));

    private final String value;
    private final Set<String> mappingKeys;

    GitHubStatus(String value, Set<String> mappingKeys) {
        this.value = value;
        this.mappingKeys = mappingKeys;
    }

    @JsonValue
    public String getValue() {
        return value;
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
}