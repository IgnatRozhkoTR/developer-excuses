package com.epam.conference.excuses.dto.genai;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OpenAIRequest {

    private String model;
    
    private List<Message> messages;
    
    private Double temperature;
    
    @JsonProperty("max_completion_tokens")
    private Integer maxCompletionTokens;
    
    @JsonProperty("reasoning_effort")
    private String reasoningEffort;
    
    @JsonProperty("response_format")
    private ResponseFormat responseFormat;

    public record Message(
        String role,
        String content
    ) {}

    public record ResponseFormat(
        String type,
        @JsonProperty("json_schema") JsonSchema jsonSchema
    ) {}

    public record JsonSchema(
        String name,
        Boolean strict,
        Map<String, Object> schema
    ) {}
}