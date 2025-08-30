package com.epam.conference.excuses.service.impl;

import com.epam.conference.excuses.dto.ExcuseResponse;
import com.epam.conference.excuses.enums.ExcuseCategory;
import com.epam.conference.excuses.service.ExcuseService;
import com.epam.conference.excuses.service.ExcuseOrchestrator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExcuseServiceImpl implements ExcuseService {
    
    private final ExcuseOrchestrator orchestrator;
    
    @Override
    public ExcuseResponse generateExcuse(ExcuseCategory requestedCategory, String language) {
        return orchestrator.orchestrate(requestedCategory, language);
    }
}