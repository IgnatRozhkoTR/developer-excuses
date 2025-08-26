package com.epam.conference.excuses.client.impl;

import com.epam.conference.excuses.client.GitHubClient;
import com.epam.conference.excuses.config.properties.ApiProperties;
import com.epam.conference.excuses.dto.external.GitHubStatusResponse;
import com.epam.conference.excuses.enums.GitHubStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientException;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "api.demo-mode", havingValue = "false", matchIfMissing = true)
public class GitHubStatusClientImpl implements GitHubClient {
    
    private static final String STATUS_ENDPOINT = "/summary.json";
    
    private final RestTemplate githubApiRestTemplate;
    private final ApiProperties apiProperties;
    
    @Override
    public GitHubStatus getGitHubStatus() {
        try {
            String fullUrl = apiProperties.github().baseUrl() + STATUS_ENDPOINT;
            GitHubStatusResponse response = githubApiRestTemplate.getForObject(fullUrl, GitHubStatusResponse.class);
            if (response == null) {
                return GitHubStatus.OPERATIONAL;
            }
            return mapToGitHubStatus(response);
        } catch (Exception error) {
            log.error("Error fetching GitHub status: {}", error.getMessage());
            return handleGitHubStatusApiError(error);
        }
    }
    
    private GitHubStatus mapToGitHubStatus(GitHubStatusResponse response) {
        GitHubStatus incidentStatus = getStatusFromIncidents(response.getIncidents());
        if (incidentStatus != GitHubStatus.OPERATIONAL) {
            return incidentStatus;
        }
        
        return getStatusFromComponents(response.getComponents());
    }
    
    private GitHubStatus getStatusFromIncidents(List<GitHubStatusResponse.Incident> incidents) {
        if (incidents == null || incidents.isEmpty()) {
            return GitHubStatus.OPERATIONAL;
        }
        
        for (GitHubStatusResponse.Incident incident : incidents) {
            if (incident.getResolvedAt() != null) {
                continue;
            }
            
            GitHubStatus status = GitHubStatus.fromStatusString(incident.getImpact());
            if (status != GitHubStatus.OPERATIONAL) {
                return status;
            }
        }
        
        return GitHubStatus.OPERATIONAL;
    }
    
    private GitHubStatus getStatusFromComponents(List<GitHubStatusResponse.Component> components) {
        if (components == null || components.isEmpty()) {
            return GitHubStatus.OPERATIONAL;
        }
        
        GitHubStatus worstStatus = GitHubStatus.OPERATIONAL;
        
        for (GitHubStatusResponse.Component component : components) {
            GitHubStatus componentStatus = GitHubStatus.fromStatusString(component.getStatus());
            
            if (componentStatus == GitHubStatus.MAJOR_OUTAGE) {
                return GitHubStatus.MAJOR_OUTAGE;
            }
            
            if (componentStatus.ordinal() > worstStatus.ordinal()) {
                worstStatus = componentStatus;
            }
        }
        
        return worstStatus;
    }
    
    private GitHubStatus handleGitHubStatusApiError(Throwable error) {
        if (error instanceof RestClientException restException) {
            log.error("GitHub Status API error: {}", restException.getMessage());
        } else {
            log.error("Unexpected error calling GitHub Status API", error);
        }
        return GitHubStatus.MAJOR_OUTAGE;
    }
    
}