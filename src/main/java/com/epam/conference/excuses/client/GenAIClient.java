package com.epam.conference.excuses.client;

import com.epam.conference.excuses.dto.genai.ExcuseGenerationResponse;

import java.util.Map;

public interface GenAIClient {
    
    ExcuseGenerationResponse generateExcuse(String category, String language, Map<String, String> conditions);
}