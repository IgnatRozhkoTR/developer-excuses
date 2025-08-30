package com.epam.conference.excuses.client.impl;

import com.epam.conference.excuses.client.GenAIClient;
import com.epam.conference.excuses.config.properties.GenAIProperties;
import com.epam.conference.excuses.dto.genai.ExcuseGenerationResponse;
import com.epam.conference.excuses.dto.genai.OpenAIRequest;
import com.epam.conference.excuses.dto.genai.OpenAIResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "excuses.generation.mode", havingValue = "genai", matchIfMissing = false)
public class GenAIClientImpl implements GenAIClient {
    
    private static final String CHAT_COMPLETIONS_ENDPOINT = "/chat/completions";
    private static final String SYSTEM_PROMPT = "You are a developer excuse generator. Generate creative, humorous excuses. RULES: 1) Keep excuses SHORT (1-2 sentences max), 2) Only mention 1-2 most relevant conditions, not all, 3) Make it sound natural, not like a status report";
    
    private final RestTemplate genAIRestTemplate;
    private final GenAIProperties genAIProperties;
    private final ObjectMapper objectMapper;
    
    @Override
    public ExcuseGenerationResponse generateExcuse(String category, String language, Map<String, String> conditions) {
        try {
            log.debug("Generating excuse for category: {}, language: {}, conditions: {}", category, language, conditions);
            
            String userContent = String.format(
                "Generate excuses in %s for category: %s with conditions: %s", 
                language, category, conditions
            );
            
            OpenAIRequest request = buildOpenAIRequest(userContent);
            
            OpenAIResponse response = genAIRestTemplate.postForObject(
                genAIProperties.api().baseUrl() + CHAT_COMPLETIONS_ENDPOINT,
                request,
                OpenAIResponse.class
            );
            
            if (response == null || response.getChoices() == null || response.getChoices().isEmpty()) {
                throw new RuntimeException("Invalid response from GenAI API");
            }
            
            String content = response.getChoices().get(0).message().content();
            ExcuseGenerationResponse excuseResponse = objectMapper.readValue(content, ExcuseGenerationResponse.class);
            
            log.debug("Generated excuse response: {}", excuseResponse);
            return excuseResponse;
            
        } catch (Exception error) {
            log.error("Error generating excuse for category {}: {}", category, error.getMessage());
            return handleGenAIError(error);
        }
    }
    
    private OpenAIRequest buildOpenAIRequest(String userContent) {
        return OpenAIRequest.builder()
            .model(genAIProperties.api().model())
            .temperature(genAIProperties.api().temperature())
            .maxCompletionTokens(genAIProperties.api().maxCompletionTokens())
            .reasoningEffort(genAIProperties.api().reasoningEffort())
            .messages(List.of(
                new OpenAIRequest.Message("system", SYSTEM_PROMPT),
                new OpenAIRequest.Message("user", userContent)
            ))
            .responseFormat(new OpenAIRequest.ResponseFormat(
                "json_schema",
                new OpenAIRequest.JsonSchema(
                    "excuse_generation_response",
                    true,
                    buildJsonSchema()
                )
            ))
            .build();
    }
    
    private Map<String, Object> buildJsonSchema() {
        return Map.of(
            "type", "object",
            "properties", Map.of(
                "primary", Map.of("type", "string"),
                "alternatives", Map.of(
                    "type", "array",
                    "items", Map.of("type", "string"),
                    "minItems", 3,
                    "maxItems", 5
                )
            ),
            "required", List.of("primary", "alternatives"),
            "additionalProperties", false
        );
    }
    
    private ExcuseGenerationResponse handleGenAIError(Throwable error) {
        if (error instanceof RestClientException restException) {
            log.error("GenAI API error: {}", restException.getMessage());
        } else {
            log.error("Unexpected error calling GenAI API", error);
        }
        
        return ExcuseGenerationResponse.builder()
            .primary("The AI is having an existential crisis and refuses to generate excuses")
            .alternatives(List.of(
                "The neural network is on strike",
                "My reasoning tokens have gone on vacation"
            ))
            .build();
    }
}