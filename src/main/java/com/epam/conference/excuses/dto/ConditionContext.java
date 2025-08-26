package com.epam.conference.excuses.dto;

import com.epam.conference.excuses.model.CoffeeLevel;
import com.epam.conference.excuses.model.DayType;
import com.epam.conference.excuses.model.GitHubStatus;
import com.epam.conference.excuses.model.WeatherCondition;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConditionContext {
    
    @NotNull
    @JsonProperty("weather")
    private WeatherCondition weather;
    
    @NotNull
    @JsonProperty("github_status")
    private GitHubStatus githubStatus;
    
    @NotNull
    @JsonProperty("day_type")
    private DayType dayType;
    
    @JsonProperty("is_end_of_sprint")
    private boolean isEndOfSprint;
    
    @JsonProperty("temperature")
    private Double temperature;
    
    @JsonProperty("team_size")
    private Integer teamSize;
    
    @JsonProperty("coffee_level")
    private CoffeeLevel coffeeLevel;
}