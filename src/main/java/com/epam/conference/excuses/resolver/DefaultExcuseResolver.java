package com.epam.conference.excuses.resolver;

import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.dto.ExcuseResult;
import com.epam.conference.excuses.enums.ExcuseCategory;
import com.epam.conference.excuses.enums.ExcuseSource;
import com.epam.conference.excuses.service.ExcusePoolService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Map;

@Slf4j
@Component
@Order(5)
@RequiredArgsConstructor
public class DefaultExcuseResolver implements ExcuseResolver {
    
    private final ExcusePoolService excusePoolService;
    
    @Override
    public ExcuseResult resolve(ExcuseContext context) {
        try {
            ExcuseCategory category = context.getRequestedCategory() != null 
                ? context.getRequestedCategory() 
                : ExcuseCategory.GENERAL;
            
            String excuse = generateExcuse(category);
            Map<String, String> conditions = Collections.emptyMap();
            
            return new ExcuseResult(excuse, conditions);
                    
        } catch (Exception e) {
            log.error("Error resolving default excuse", e);
            return new ExcuseResult(null, Collections.emptyMap());
        }
    }
    
    private String generateExcuse(ExcuseCategory category) {
        return excusePoolService.getRandomExcuse(category);
    }
    
    @Override
    public ExcuseSource getSource() {
        return ExcuseSource.DEFAULT;
    }
}