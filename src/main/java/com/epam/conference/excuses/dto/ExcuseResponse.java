package com.epam.conference.excuses.dto;

import com.epam.conference.excuses.enums.ExcuseCategory;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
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
    private Map<String, List<String>> conditions;
    
    @JsonProperty("alternativeExcuses")
    private List<String> alternativeExcuses;

    @JsonProperty("language")
    private String language;
}