package com.epam.conference.excuses.service;

import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.contributor.ExcuseContributor;
import com.epam.conference.excuses.dto.ExcuseResponse;
import com.epam.conference.excuses.enums.ExcuseCategory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExcuseOrchestrator {

    private final List<ExcuseContributor> contributors;
    private final ExcuseContextService contextService;

    public ExcuseResponse orchestrate(ExcuseCategory requestedCategory, String language) {
        log.debug("Starting excuse orchestration for category: {} with language: {}", requestedCategory, language);
        
        ExcuseContext context = new ExcuseContext();
        context.setRequestedCategory(requestedCategory);
        context.setLanguage(language);

        for (ExcuseContributor contributor : contributors) {
            contributor.contribute(context);
        }

        return contextService.buildResponse(context);
    }
}