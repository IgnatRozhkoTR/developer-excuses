package com.epam.conference.excuses.service.impl;

import com.epam.conference.excuses.client.GenAIClient;
import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.dto.ExcuseResponse;
import com.epam.conference.excuses.dto.genai.ExcuseGenerationResponse;
import com.epam.conference.excuses.enums.ExcuseCategory;
import com.epam.conference.excuses.service.ExcuseContextService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Slf4j
@Service
@Primary
@RequiredArgsConstructor
@ConditionalOnProperty(name = "excuses.generation.mode", havingValue = "genai")
public class GenAIExcuseContextService implements ExcuseContextService {

    private final GenAIClient genAIClient;
    
    @Qualifier("excuseContextServiceImpl")
    private final ExcuseContextService fallbackService;
    
    @Override
    public ExcuseResponse buildResponse(ExcuseContext context) {
        Map<String, String> conditions = extractConditions(context);
        ExcuseCategory category = context.getRequestedCategory() != null 
            ? context.getRequestedCategory() 
            : ExcuseCategory.GENERAL;
        String language = context.getLanguage() != null ? context.getLanguage() : "English";
        
        try {
            ExcuseGenerationResponse genAIResponse = genAIClient.generateExcuse(
                category.name(), 
                language, 
                conditions
            );
            
            return buildResponseFromGenAI(genAIResponse, category, context);
        } catch (Exception e) {
            log.error("Failed to generate excuse using GenAI, falling back to predefined excuses", e);
            return fallbackService.buildResponse(context);
        }
    }
    
    private Map<String, String> extractConditions(ExcuseContext context) {
        return new HashMap<>(context.getConditions());
    }
    
    private ExcuseResponse buildResponseFromGenAI(
            ExcuseGenerationResponse genAIResponse, 
            ExcuseCategory category, 
            ExcuseContext context) {
        
        Map<String, List<String>> conditionsForResponse = context.getConditions().entrySet().stream()
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> List.of(entry.getValue()),
                (existing, replacement) -> existing,
                TreeMap::new
            ));
        
        return ExcuseResponse.builder()
            .excuse(genAIResponse.getPrimary())
            .alternativeExcuses(genAIResponse.getAlternatives())
            .category(category)
            .conditions(conditionsForResponse)
            .build();
    }
}