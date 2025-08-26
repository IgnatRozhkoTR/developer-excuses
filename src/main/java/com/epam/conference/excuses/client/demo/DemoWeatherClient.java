package com.epam.conference.excuses.client.demo;

import com.epam.conference.excuses.client.WeatherClient;
import com.epam.conference.excuses.enums.WeatherCondition;
import com.epam.conference.excuses.service.RandomService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "api.demo-mode", havingValue = "true")
public class DemoWeatherClient implements WeatherClient {
    
    private final RandomService randomService;

    @Override
    public WeatherCondition getWeatherCondition(String city) {
        log.debug("Demo mode: returning random weather condition for city: {}", city);
        
        WeatherCondition[] conditions = WeatherCondition.values();
        return randomService.getRandomElement(conditions);
    }
}