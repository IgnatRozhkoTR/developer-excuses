package com.epam.conference.excuses.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@ConfigurationProperties(prefix = "datacenter")
@Data
public class DatacenterProperties {
    
    private List<Location> locations = new ArrayList<>();
    
    @Data
    public static class Location {
        private String city;
        private String region;
        private String country;
    }
}