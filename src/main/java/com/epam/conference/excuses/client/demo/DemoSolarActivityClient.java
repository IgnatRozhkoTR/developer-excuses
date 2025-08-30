package com.epam.conference.excuses.client.demo;

import com.epam.conference.excuses.client.SolarActivityClient;
import com.epam.conference.excuses.enums.SolarActivityLevel;
import com.epam.conference.excuses.service.RandomService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "api.demo-mode", havingValue = "true")
public class DemoSolarActivityClient implements SolarActivityClient {
    
    private final RandomService randomService;

    @Override
    public SolarActivityLevel getSolarActivityLevel() {
        log.debug("Demo mode: returning random solar activity level");
        
        SolarActivityLevel[] levels = SolarActivityLevel.values();
        return randomService.getRandomElement(levels);
    }
}