package com.epam.conference.excuses.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "time")
public record TimeProperties(
    int fridayReadonlyHour,
    int workdayEndHour
) {}