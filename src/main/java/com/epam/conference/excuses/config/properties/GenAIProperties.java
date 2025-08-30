package com.epam.conference.excuses.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "excuses.generation")
public record GenAIProperties(
    String mode,
    Api api
) {

    public record Api(
        String baseUrl,
        String apiKey,
        String reasoningEffort,
        String model,
        Double temperature,
        Integer maxCompletionTokens
    ) {}
}