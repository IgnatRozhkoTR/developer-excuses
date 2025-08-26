package com.epam.conference.excuses.client.impl;

import com.epam.conference.excuses.client.WeatherClient;
import com.epam.conference.excuses.config.properties.ApiProperties;
import com.epam.conference.excuses.dto.external.WeatherApiResponse;
import com.epam.conference.excuses.enums.WeatherCondition;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "api.demo-mode", havingValue = "false", matchIfMissing = true)
public class WeatherApiClientImpl implements WeatherClient {
    
    private static final String WEATHER_ENDPOINT = "/weather";
    
    private final RestTemplate weatherApiRestTemplate;
    private final ApiProperties apiProperties;
    
    @Override
    public WeatherCondition getWeatherCondition(String city) {
        try {
            URI uri = UriComponentsBuilder.fromHttpUrl(apiProperties.weather().baseUrl() + WEATHER_ENDPOINT)
                .queryParam("q", city)
                .queryParam("appid", apiProperties.weather().apiKey())
                .queryParam("units", "metric")
                .build()
                .toUri();
                
            WeatherApiResponse response = weatherApiRestTemplate.getForObject(uri, WeatherApiResponse.class);
            if (response == null) {
                return WeatherCondition.CLEAR;
            }
            return mapToWeatherCondition(response);
        } catch (Exception error) {
            log.error("Error fetching weather for city {}: {}", city, error.getMessage());
            return handleWeatherApiError(error);
        }
    }
    
    private WeatherCondition mapToWeatherCondition(WeatherApiResponse response) {
        if (response.getWeather() == null || response.getWeather().isEmpty()) {
            return WeatherCondition.CLEAR;
        }
        
        WeatherApiResponse.Weather weather = response.getWeather().getFirst();
        return WeatherCondition.fromOpenWeatherMapId(weather.getId());
    }
    
    private WeatherCondition handleWeatherApiError(Throwable error) {
        if (error instanceof RestClientException restException) {
            log.error("Weather API error: {}", restException.getMessage());
        } else {
            log.error("Unexpected error calling Weather API", error);
        }
        return WeatherCondition.EXTREME;
    }
    
}