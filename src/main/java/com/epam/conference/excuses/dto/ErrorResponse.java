package com.epam.conference.excuses.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {
    
    @NotBlank
    @JsonProperty("message")
    private String message;
    
    @NotNull
    @JsonProperty("timestamp")
    private LocalDateTime timestamp;
    
    @NotBlank
    @JsonProperty("path")
    private String path;
    
    @Positive
    @JsonProperty("status")
    private Integer status;
}