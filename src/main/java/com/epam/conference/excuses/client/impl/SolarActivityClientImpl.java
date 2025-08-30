package com.epam.conference.excuses.client.impl;

import com.epam.conference.excuses.client.SolarActivityClient;
import com.epam.conference.excuses.config.properties.ApiProperties;
import com.epam.conference.excuses.enums.SolarActivityLevel;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientException;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "api.demo-mode", havingValue = "false", matchIfMissing = true)
public class SolarActivityClientImpl implements SolarActivityClient {
    
    private static final String NOAA_K_INDEX_ENDPOINT = "https://services.swpc.noaa.gov/products/noaa-planetary-k-index.json";
    
    private final RestTemplate solarApiRestTemplate;
    private final ApiProperties apiProperties;
    
    @Override
    public SolarActivityLevel getSolarActivityLevel() {
        try {
            JsonNode[] response = solarApiRestTemplate.getForObject(NOAA_K_INDEX_ENDPOINT, JsonNode[].class);
            if (response == null || response.length == 0) {
                return SolarActivityLevel.QUIET;
            }
            return mapToSolarActivityLevel(response);
        } catch (Exception error) {
            log.error("Error fetching solar activity: {}", error.getMessage());
            return handleSolarActivityApiError(error);
        }
    }
    
    private SolarActivityLevel mapToSolarActivityLevel(JsonNode[] response) {
        if (response.length < 2) {
            return SolarActivityLevel.QUIET;
        }
        
        JsonNode latestEntry = response[response.length - 1];
        if (latestEntry == null || !latestEntry.has(1)) {
            return SolarActivityLevel.QUIET;
        }
        
        try {
            double kIndex = latestEntry.get(1).asDouble();
            return SolarActivityLevel.fromKIndex(kIndex);
        } catch (Exception e) {
            log.error("Error parsing K-index value", e);
            return SolarActivityLevel.QUIET;
        }
    }
    
    private SolarActivityLevel handleSolarActivityApiError(Throwable error) {
        if (error instanceof RestClientException restException) {
            log.error("Solar Activity API error: {}", restException.getMessage());
        } else {
            log.error("Unexpected error calling Solar Activity API", error);
        }
        return SolarActivityLevel.SEVERE_STORM;
    }
    
}