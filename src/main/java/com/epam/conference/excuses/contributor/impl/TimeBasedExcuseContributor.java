package com.epam.conference.excuses.contributor.impl;

import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.contributor.BaseExcuseContributor;
import com.epam.conference.excuses.enums.ExcuseCategory;
import com.epam.conference.excuses.enums.ExcuseSource;
import com.epam.conference.excuses.enums.TimeCondition;
import com.epam.conference.excuses.service.ExcusePoolService;
import com.epam.conference.excuses.service.TimeBasedExcuseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Slf4j
@Component
@Order(20)
@RequiredArgsConstructor
public class TimeBasedExcuseContributor extends BaseExcuseContributor {

    private static final int FRIDAY_AFTERNOON_START_HOUR = 12;
    private static final int END_OF_WORKDAY_HOUR = 16;

    private final ExcusePoolService excusePoolService;
    private final TimeBasedExcuseService timeBasedExcuseService;

    @Override
    public Set<ExcuseCategory> getSupportedCategories() {
        return Set.of(ExcuseCategory.DEPLOYMENT, ExcuseCategory.DEADLINE);
    }

    @Override
    public void contribute(ExcuseContext context) {
        try {
            TimeCondition timeCondition = determineCurrentTimeCondition();
            Map<String, String> conditions = new HashMap<>();

            if (timeCondition != null) {
                String excuse = generateExcuseForTimeCondition(timeCondition);
                if (excuse != null) {
                    ExcuseCategory category = context.getRequestedCategory();
                    boolean isRelevant = isTimeConditionRelevant(category);
                    context.addExcuse(excuse, ExcuseSource.TIME_BASED, isRelevant);
                }
                conditions.put(timeCondition.getConditionName(), timeCondition.name());
            }

            context.addConditions(conditions);
        } catch (Exception e) {
            log.error("Error resolving time-based excuse", e);
        }
    }

    private TimeCondition determineCurrentTimeCondition() {
        if (isWeekend()) {
            return null;
        }

        if (isFridayAfternoon()) {
            return TimeCondition.FRIDAY_AFTERNOON;
        }

        if (isEndOfWorkday()) {
            return TimeCondition.END_OF_WORKDAY;
        }

        return null;
    }

    private boolean isWeekend() {
        LocalDateTime now = LocalDateTime.now();
        DayOfWeek dayOfWeek = now.getDayOfWeek();
        return dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY;
    }

    private boolean isFridayAfternoon() {
        LocalDateTime now = LocalDateTime.now();
        return now.getDayOfWeek() == DayOfWeek.FRIDAY &&
               now.getHour() >= FRIDAY_AFTERNOON_START_HOUR;
    }

    private boolean isEndOfWorkday() {
        LocalDateTime now = LocalDateTime.now();
        return now.getHour() >= END_OF_WORKDAY_HOUR;
    }

    private String generateExcuseForTimeCondition(TimeCondition timeCondition) {
        return excusePoolService.getTimeExcuse(timeCondition);
    }

    private boolean isTimeConditionRelevant(ExcuseCategory category) {
        return category == ExcuseCategory.DEPLOYMENT || category == ExcuseCategory.DEADLINE;
    }
}