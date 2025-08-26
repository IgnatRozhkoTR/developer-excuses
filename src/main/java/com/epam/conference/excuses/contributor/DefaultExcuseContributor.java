package com.epam.conference.excuses.contributor;

import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.model.ExcuseCategory;
import com.epam.conference.excuses.service.ExcusePoolService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DefaultExcuseContributor implements ExcuseContributor {
    
    private final ExcusePoolService excusePoolService;
    
    @Override
    public void contribute(ExcuseContext context) {
        try {
            ExcuseCategory categoryToUse = context.getRequestedCategory() != null 
                ? context.getRequestedCategory() 
                : ExcuseCategory.GENERAL;
            
            String excuse = excusePoolService.getRandomExcuse(categoryToUse);
            context.addExcuse(excuse, "default", getPriority());
            
            context.addCondition("category", categoryToUse.getValue());
            context.addCondition("fallback", true);
            
        } catch (Exception e) {
            log.error("Error contributing default excuse data to context", e);
        }
    }
    
    @Override
    public int getPriority() {
        return 10;
    }
    
}