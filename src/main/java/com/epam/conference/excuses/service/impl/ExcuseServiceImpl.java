package com.epam.conference.excuses.service.impl;

import com.epam.conference.excuses.resolver.ExcuseResolver;
import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.dto.ExcuseResponse;
import com.epam.conference.excuses.dto.ExcuseResult;
import com.epam.conference.excuses.enums.ExcuseCategory;
import com.epam.conference.excuses.service.ExcuseService;
import com.epam.conference.excuses.service.ExcuseContextService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExcuseServiceImpl implements ExcuseService {
    
    private final List<ExcuseResolver> resolvers;
    private final ExcuseContextService excuseContextService;
    
    @Override
    public ExcuseResponse generateExcuse(ExcuseCategory requestedCategory) {
        ExcuseContext context = new ExcuseContext();
        context.setRequestedCategory(requestedCategory);
        
        resolvers.forEach(resolver -> {
            try {
                ExcuseResult result = resolver.resolve(context);
                if (result.hasExcuse()) {
                    context.addExcuse(result.excuse(), resolver.getSource());
                }
                context.addConditions(result.conditions());
            } catch (Exception e) {
                log.warn("Resolver {} failed: {}", resolver.getClass().getSimpleName(), e.getMessage());
            }
        });
        
        return excuseContextService.buildResponse(context);
    }
}