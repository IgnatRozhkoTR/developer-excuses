package com.epam.conference.excuses.dto;

import com.epam.conference.excuses.model.ExcuseCategory;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExcuseResponse {
    
    @NotBlank
    @JsonProperty("excuse")
    private String excuse;
    
    @NotNull
    @JsonProperty("category")
    private ExcuseCategory category;
    
    @JsonProperty("conditions")
    private Map<String, Object> conditions;
    
    @NotNull
    @JsonProperty("timestamp")
    private LocalDateTime timestamp;
}