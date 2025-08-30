package com.epam.conference.excuses.client.impl;

import com.epam.conference.excuses.client.DataCenterClient;
import com.epam.conference.excuses.config.properties.ApiProperties;
import com.epam.conference.excuses.enums.DataCenterStatus;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "api.demo-mode", havingValue = "false", matchIfMissing = true)
public class DataCenterClientImpl implements DataCenterClient {
    
    private static final String INCIDENTS_ENDPOINT = "/incidents.json";
    
    private final RestTemplate googleCloudApiRestTemplate;
    private final ApiProperties apiProperties;
    
    @Override
    public Map<String, DataCenterStatus> getDataCenterStatuses(List<String> regions) {
        Map<String, DataCenterStatus> statuses = new HashMap<>();
        
        try {
            String fullUrl = apiProperties.googleCloud().baseUrl() + INCIDENTS_ENDPOINT;
            JsonNode[] incidents = googleCloudApiRestTemplate.getForObject(fullUrl, JsonNode[].class);
            
            if (incidents == null || incidents.length == 0) {
                return populateAllOperational(regions);
            }
            
            return extractStatusesFromIncidents(incidents, regions);
        } catch (Exception error) {
            log.error("Error fetching data center statuses: {}", error.getMessage());
            return handleDataCenterApiError(regions, error);
        }
    }
    
    private Map<String, DataCenterStatus> extractStatusesFromIncidents(JsonNode[] incidents, List<String> regions) {
        Map<String, DataCenterStatus> statuses = new HashMap<>();
        
        if (regions == null || regions.isEmpty()) {
            statuses.put("global", getWorstStatusFromIncidents(incidents, null));
            return statuses;
        }
        
        for (String region : regions) {
            DataCenterStatus status = getWorstStatusFromIncidents(incidents, region);
            statuses.put(region, status);
        }
        
        return statuses;
    }
    
    private DataCenterStatus getWorstStatusFromIncidents(JsonNode[] incidents, String region) {
        DataCenterStatus worstStatus = DataCenterStatus.OPERATIONAL;
        
        for (JsonNode incident : incidents) {
            if (!isIncidentActive(incident)) {
                continue;
            }
            
            if (region != null && !isIncidentInRegion(incident, region)) {
                continue;
            }
            
            DataCenterStatus incidentStatus = extractStatusFromIncident(incident);
            if (incidentStatus == DataCenterStatus.MAJOR_OUTAGE) {
                return DataCenterStatus.MAJOR_OUTAGE;
            }
            
            if (incidentStatus.ordinal() > worstStatus.ordinal()) {
                worstStatus = incidentStatus;
            }
        }
        
        return worstStatus;
    }
    
    private boolean isIncidentActive(JsonNode incident) {
        JsonNode endNode = incident.get("end");
        return endNode == null || endNode.isNull();
    }
    
    private boolean isIncidentInRegion(JsonNode incident, String region) {
        JsonNode affectedProducts = incident.get("affected_products");
        if (affectedProducts == null || !affectedProducts.isArray()) {
            return false;
        }
        
        for (JsonNode product : affectedProducts) {
            JsonNode title = product.get("title");
            if (title != null && title.asText().toLowerCase().contains(region.toLowerCase())) {
                return true;
            }
        }
        
        return false;
    }
    
    private DataCenterStatus extractStatusFromIncident(JsonNode incident) {
        JsonNode severityNode = incident.get("severity");
        if (severityNode == null) {
            return DataCenterStatus.OPERATIONAL;
        }
        
        return DataCenterStatus.fromSeverity(severityNode.asText());
    }
    
    private Map<String, DataCenterStatus> populateAllOperational(List<String> regions) {
        Map<String, DataCenterStatus> statuses = new HashMap<>();
        
        if (regions == null || regions.isEmpty()) {
            statuses.put("global", DataCenterStatus.OPERATIONAL);
        } else {
            for (String region : regions) {
                statuses.put(region, DataCenterStatus.OPERATIONAL);
            }
        }
        
        return statuses;
    }
    
    private Map<String, DataCenterStatus> handleDataCenterApiError(List<String> regions, Throwable error) {
        if (error instanceof RestClientException restException) {
            log.error("Google Cloud Status API error: {}", restException.getMessage());
        } else {
            log.error("Unexpected error calling Google Cloud Status API", error);
        }
        
        Map<String, DataCenterStatus> statuses = new HashMap<>();
        if (regions == null || regions.isEmpty()) {
            statuses.put("global", DataCenterStatus.MAJOR_OUTAGE);
        } else {
            for (String region : regions) {
                statuses.put(region, DataCenterStatus.MAJOR_OUTAGE);
            }
        }
        
        return statuses;
    }
}