package com.epam.conference.excuses.contributor;

import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.model.DayType;
import com.epam.conference.excuses.service.ExcusePoolService;
import com.epam.conference.excuses.service.TimeBasedExcuseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TimeBasedExcuseContributor implements ExcuseContributor {
    
    private final TimeBasedExcuseService timeBasedExcuseService;
    private final ExcusePoolService excusePoolService;
    
    @Override
    public void contribute(ExcuseContext context) {
        try {
            DayType dayType = timeBasedExcuseService.determineDayType();
            boolean isFridayAfternoon = timeBasedExcuseService.isFridayAfternoon();
            
            context.addCondition("day_type", dayType.getValue());
            context.addCondition("friday_afternoon", isFridayAfternoon);
            
            if (isFridayAfternoon) {
                String excuse = excusePoolService.getTimeBasedExcuse(dayType);
                context.addExcuse(excuse, "time_based", getPriority());
            }
            
        } catch (Exception e) {
            log.error("Error contributing time-based data to excuse context", e);
        }
    }
    
    @Override
    public int getPriority() {
        return 75;
    }
    
}