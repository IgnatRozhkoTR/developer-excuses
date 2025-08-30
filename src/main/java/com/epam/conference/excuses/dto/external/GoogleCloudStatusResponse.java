package com.epam.conference.excuses.dto.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class GoogleCloudStatusResponse {
    
    private List<Incident> incidents;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Incident {
        @JsonProperty("id")
        private String id;
        
        @JsonProperty("number")
        private Integer number;
        
        @JsonProperty("begin")
        private String begin;
        
        @JsonProperty("end")
        private String end;
        
        @JsonProperty("severity")
        private String severity;
        
        @JsonProperty("service_name")
        private String serviceName;
        
        @JsonProperty("service_id")
        private String serviceId;
        
        @JsonProperty("locations")
        private List<Location> locations;
        
        @JsonProperty("current_state")
        private String currentState;
        
        @JsonProperty("updates")
        private List<Update> updates;
        
        public boolean isActive() {
            return end == null || end.isEmpty();
        }
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Location {
        @JsonProperty("id")
        private String id;
        
        @JsonProperty("name")
        private String name;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Update {
        @JsonProperty("when")
        private String when;
        
        @JsonProperty("text")
        private String text;
        
        @JsonProperty("state")
        private String state;
    }
}