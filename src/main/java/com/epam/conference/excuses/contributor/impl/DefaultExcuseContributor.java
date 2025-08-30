package com.epam.conference.excuses.contributor.impl;

import com.epam.conference.excuses.contributor.ExcuseContributor;
import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.enums.ExcuseCategory;
import com.epam.conference.excuses.enums.ExcuseSource;
import com.epam.conference.excuses.service.ExcusePoolService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

@Component
@Order(50)
@RequiredArgsConstructor
@Slf4j
public class DefaultExcuseContributor implements ExcuseContributor {
    
    private final ExcusePoolService poolService;
    
    @Override
    public void contribute(ExcuseContext context) {
        try {
            ExcuseCategory category = context.getRequestedCategory() != null 
                ? context.getRequestedCategory() 
                : ExcuseCategory.GENERAL;
            
            String excuse = generateDefaultExcuse(category);
            Map<String, String> conditions = Collections.emptyMap();
            
            if (excuse != null) {
                context.addExcuse(excuse, ExcuseSource.DEFAULT, true);
            }
            context.addConditions(conditions);
        } catch (Exception e) {
            log.error("Error resolving default excuse", e);
        }
    }
    
    @Override
    public Set<ExcuseCategory> getSupportedCategories() {
        return EnumSet.allOf(ExcuseCategory.class);
    }
    
    private String generateDefaultExcuse(ExcuseCategory category) {
        if (category == null) {
            category = ExcuseCategory.GENERAL;
        }
        return poolService.getRandomExcuse(category);
    }
}