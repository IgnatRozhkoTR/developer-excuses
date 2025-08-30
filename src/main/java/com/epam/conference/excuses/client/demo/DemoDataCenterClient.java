package com.epam.conference.excuses.client.demo;

import com.epam.conference.excuses.client.DataCenterClient;
import com.epam.conference.excuses.enums.DataCenterStatus;
import com.epam.conference.excuses.service.RandomService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "api.demo-mode", havingValue = "true")
public class DemoDataCenterClient implements DataCenterClient {
    
    private final RandomService randomService;

    @Override
    public Map<String, DataCenterStatus> getDataCenterStatuses(List<String> regions) {
        log.debug("Demo mode: returning random data center statuses for regions: {}", regions);
        
        Map<String, DataCenterStatus> statuses = new HashMap<>();
        DataCenterStatus[] statusValues = DataCenterStatus.values();
        
        if (regions == null || regions.isEmpty()) {
            statuses.put("global", randomService.getRandomElement(statusValues));
        } else {
            for (String region : regions) {
                statuses.put(region, randomService.getRandomElement(statusValues));
            }
        }
        
        return statuses;
    }
}