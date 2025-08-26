package com.epam.conference.excuses.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@ConfigurationProperties(prefix = "excuses.pools")
@Data
public class ExcusePoolProperties {
    
    private Map<String, List<String>> category = new HashMap<>();
    private Map<String, List<String>> weather = new HashMap<>();
    private Map<String, List<String>> github = new HashMap<>();
    private Map<String, List<String>> time = new HashMap<>();
    private Map<String, List<String>> coffee = new HashMap<>();
}