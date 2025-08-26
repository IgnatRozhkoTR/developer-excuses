package com.epam.conference.excuses.dto.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class GitHubStatusResponse {
    
    @JsonProperty("page")
    private Page page;
    
    @JsonProperty("components")
    private List<Component> components;
    
    @JsonProperty("incidents")
    private List<Incident> incidents;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Page {
        @JsonProperty("id")
        private String id;
        
        @JsonProperty("name")
        private String name;
        
        @JsonProperty("url")
        private String url;
        
        @JsonProperty("updated_at")
        private LocalDateTime updatedAt;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Component {
        @JsonProperty("id")
        private String id;
        
        @JsonProperty("name")
        private String name;
        
        @JsonProperty("status")
        private String status;
        
        @JsonProperty("created_at")
        private LocalDateTime createdAt;
        
        @JsonProperty("updated_at")
        private LocalDateTime updatedAt;
        
        @JsonProperty("position")
        private Integer position;
        
        @JsonProperty("description")
        private String description;
        
        @JsonProperty("group_id")
        private String groupId;
        
        @JsonProperty("page_id")
        private String pageId;
        
        @JsonProperty("group")
        private Boolean group;
        
        @JsonProperty("only_show_if_degraded")
        private Boolean onlyShowIfDegraded;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Incident {
        @JsonProperty("id")
        private String id;
        
        @JsonProperty("name")
        private String name;
        
        @JsonProperty("status")
        private String status;
        
        @JsonProperty("created_at")
        private LocalDateTime createdAt;
        
        @JsonProperty("updated_at")
        private LocalDateTime updatedAt;
        
        @JsonProperty("monitoring_at")
        private LocalDateTime monitoringAt;
        
        @JsonProperty("resolved_at")
        private LocalDateTime resolvedAt;
        
        @JsonProperty("impact")
        private String impact;
        
        @JsonProperty("shortlink")
        private String shortlink;
        
        @JsonProperty("started_at")
        private LocalDateTime startedAt;
        
        @JsonProperty("page_id")
        private String pageId;
        
        @JsonProperty("incident_updates")
        private List<IncidentUpdate> incidentUpdates;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class IncidentUpdate {
        @JsonProperty("id")
        private String id;
        
        @JsonProperty("status")
        private String status;
        
        @JsonProperty("body")
        private String body;
        
        @JsonProperty("incident_id")
        private String incidentId;
        
        @JsonProperty("created_at")
        private LocalDateTime createdAt;
        
        @JsonProperty("updated_at")
        private LocalDateTime updatedAt;
        
        @JsonProperty("display_at")
        private LocalDateTime displayAt;
        
        @JsonProperty("affected_components")
        private List<AffectedComponent> affectedComponents;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class AffectedComponent {
        @JsonProperty("code")
        private String code;
        
        @JsonProperty("name")
        private String name;
        
        @JsonProperty("old_status")
        private String oldStatus;
        
        @JsonProperty("new_status")
        private String newStatus;
    }
}