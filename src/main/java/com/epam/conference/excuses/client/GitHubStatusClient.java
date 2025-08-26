package com.epam.conference.excuses.client;

import com.epam.conference.excuses.config.ApiProperties;
import com.epam.conference.excuses.dto.external.GitHubStatusResponse;
import com.epam.conference.excuses.model.GitHubStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientException;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class GitHubStatusClient {
    
    private static final String STATUS_ENDPOINT = "/api/v2/summary.json";
    
    private final RestTemplate githubApiRestTemplate;
    private final ApiProperties apiProperties;
    
    public GitHubStatus getGitHubStatus() {
        
        if (apiProperties.isDemoMode()) {
            return apiProperties.getGithub().getDemoStatus();
        }
        
        try {
            GitHubStatusResponse response = githubApiRestTemplate.getForObject(STATUS_ENDPOINT, GitHubStatusResponse.class);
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
        return GitHubStatus.OPERATIONAL;
    }
    
}