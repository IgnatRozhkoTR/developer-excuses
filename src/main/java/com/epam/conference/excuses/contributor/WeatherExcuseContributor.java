package com.epam.conference.excuses.contributor;

import com.epam.conference.excuses.client.WeatherApiClient;
import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.model.WeatherCondition;
import com.epam.conference.excuses.service.ExcusePoolService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class WeatherExcuseContributor implements ExcuseContributor {
    
    private final WeatherApiClient weatherApiClient;
    private final ExcusePoolService excusePoolService;
    
    @Value("${app.weather.primary-location:Almaty}")
    private String primaryLocation;
    
    @Override
    public void contribute(ExcuseContext context) {
        try {
            WeatherCondition weatherCondition = weatherApiClient.getWeatherCondition(primaryLocation);
            
            context.addCondition("weather", weatherCondition.getValue());
            context.addCondition("weatherLocation", primaryLocation);
            
            if (weatherCondition == WeatherCondition.STORM || weatherCondition == WeatherCondition.RAIN) {
                String excuse = excusePoolService.getWeatherExcuse(weatherCondition);
                context.addExcuse(excuse, "weather", getPriority());
            }
            
        } catch (Exception e) {
            log.error("Error contributing weather data to excuse context", e);
        }
    }
    
    @Override
    public int getPriority() {
        return 90;
    }
    
}