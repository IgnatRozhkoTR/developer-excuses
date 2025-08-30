package com.epam.conference.excuses.contributor.impl;

import com.epam.conference.excuses.contributor.ExcuseContributor;
import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.enums.ExcuseCategory;
import com.epam.conference.excuses.enums.ExcuseSource;
import com.epam.conference.excuses.enums.TimeCondition;
import com.epam.conference.excuses.service.ExcusePoolService;
import com.epam.conference.excuses.util.TimeUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Slf4j
@Component
@Order(35)
@RequiredArgsConstructor
public class TimeBasedExcuseContributor implements ExcuseContributor {

    private final ExcusePoolService poolService;

    @Override
    public void contribute(ExcuseContext context) {
        try {
            LocalDateTime now = LocalDateTime.now();
            TimeCondition condition = evaluateTimeCondition(now);
            
            if (condition != null) {
                String excuse = poolService.getTimeExcuse(condition);
                Map<String, String> conditions = buildTimeConditions(condition);
                
                boolean isRelevant = getSupportedCategories().contains(context.getRequestedCategory());
                context.addExcuse(excuse, ExcuseSource.TIME_BASED, isRelevant);
                context.addConditions(conditions);
            }
        } catch (Exception e) {
            log.error("Error resolving time-based excuse", e);
        }
    }

    @Override
    public Set<ExcuseCategory> getSupportedCategories() {
        return Set.of(ExcuseCategory.DEPLOYMENT, ExcuseCategory.DEADLINE);
    }

    private TimeCondition evaluateTimeCondition(LocalDateTime now) {
        if (TimeUtils.isWeekend(now)) {
            return null;
        }
        
        if (TimeUtils.isFridayAfternoon(now)) {
            return TimeCondition.FRIDAY_AFTERNOON;
        }
        
        if (TimeUtils.isEndOfWorkday(now)) {
            return TimeCondition.END_OF_WORKDAY;
        }
        
        return null;
    }

    private Map<String, String> buildTimeConditions(TimeCondition condition) {
        Map<String, String> conditions = new HashMap<>();
        conditions.put(condition.getConditionName(), condition.name());
        return conditions;
    }
}