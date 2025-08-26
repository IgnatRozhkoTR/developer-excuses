package com.epam.conference.excuses.resolver;

import com.epam.conference.excuses.contributor.ExcuseContributor;
import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.dto.ExcuseResponse;
import com.epam.conference.excuses.model.ExcuseCategory;
import com.epam.conference.excuses.service.ExcuseContextService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Slf4j
@Component
public class ExcuseOrchestrator {
    
    private final List<ExcuseContributor> contributors;
    private final ExcuseContextService excuseContextService;
    
    @Autowired
    public ExcuseOrchestrator(List<ExcuseContributor> contributors, ExcuseContextService excuseContextService) {
        this.contributors = contributors;
        this.excuseContextService = excuseContextService;
    }
    
    public ExcuseResponse resolve(ExcuseCategory requestedCategory) {
        ExcuseContext context = new ExcuseContext();
        context.setRequestedCategory(requestedCategory);
        
        contributors.stream()
                .sorted(Comparator.comparingInt(ExcuseContributor::getPriority).reversed())
                .forEach(contributor -> {
                    try {
                        contributor.contribute(context);
                    } catch (Exception e) {
                        log.warn("Contributor {} failed: {}", contributor.getClass().getSimpleName(), e.getMessage());
                    }
                });
        
        return excuseContextService.buildResponse(context);
    }
}