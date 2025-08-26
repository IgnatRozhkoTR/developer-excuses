package com.epam.conference.excuses.service;

import com.epam.conference.excuses.dto.ExcuseResponse;
import com.epam.conference.excuses.model.ExcuseCategory;
import com.epam.conference.excuses.resolver.ExcuseOrchestrator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExcuseService {
    
    private final ExcuseOrchestrator orchestrator;
    
    public ExcuseResponse generateExcuse(ExcuseCategory category) {
        return orchestrator.resolve(category);
    }
}