package com.epam.conference.excuses.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "excuses.processing")
public record ExcuseProcessingProperties(
    String keySeparator
) {
    public ExcuseProcessingProperties {
        keySeparator = keySeparator == null ? "_" : keySeparator;
    }
}