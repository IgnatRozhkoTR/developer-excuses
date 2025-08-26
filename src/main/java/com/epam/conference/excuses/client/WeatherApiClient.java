package com.epam.conference.excuses.client;

import com.epam.conference.excuses.config.ApiProperties;
import com.epam.conference.excuses.dto.external.WeatherApiResponse;
import com.epam.conference.excuses.model.WeatherCondition;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@Slf4j
@Component
@RequiredArgsConstructor
public class WeatherApiClient {
    
    private static final String WEATHER_ENDPOINT = "/weather";
    
    private final RestTemplate weatherApiRestTemplate;
    private final ApiProperties apiProperties;
    
    public WeatherCondition getWeatherCondition(String city) {
        
        if (apiProperties.isDemoMode()) {
            return apiProperties.getWeather().getDemoCondition();
        }
        
        try {
            URI uri = UriComponentsBuilder.fromPath(WEATHER_ENDPOINT)
                .queryParam("q", city)
                .queryParam("appid", apiProperties.getWeather().getApiKey())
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
        return WeatherCondition.CLEAR;
    }
    
}