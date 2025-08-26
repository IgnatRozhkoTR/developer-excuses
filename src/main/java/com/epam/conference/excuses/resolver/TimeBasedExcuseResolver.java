package com.epam.conference.excuses.resolver;

import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.dto.ExcuseResult;
import com.epam.conference.excuses.enums.ExcuseSource;
import com.epam.conference.excuses.enums.TimeCondition;
import com.epam.conference.excuses.service.ExcusePoolService;
import com.epam.conference.excuses.service.TimeBasedExcuseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

import static com.epam.conference.excuses.enums.TimeCondition.END_OF_WORKDAY;
import static com.epam.conference.excuses.enums.TimeCondition.FRIDAY_AFTERNOON;
import static java.util.Collections.emptyMap;

@Slf4j
@Component
@Order(3)
@RequiredArgsConstructor
public class TimeBasedExcuseResolver implements ExcuseResolver {

    private final TimeBasedExcuseService timeBasedExcuseService;
    private final ExcusePoolService excusePoolService;

    @Override
    public ExcuseResult resolve(ExcuseContext context) {
        try {
            if (timeBasedExcuseService.isFridayAfternoon()) {
                return resolve(FRIDAY_AFTERNOON);
            } else if (timeBasedExcuseService.isEndOfWorkday()) {
                return resolve(END_OF_WORKDAY);
            } else {
                return new ExcuseResult(null, emptyMap());
            }
        } catch (Exception e) {
            log.error("Error resolving time-based excuse", e);
            return new ExcuseResult(null, emptyMap());
        }
    }

    private ExcuseResult resolve(TimeCondition condition) {
        Map<String, String> conditions = new HashMap<>();
        String excuse = excusePoolService.getTimeExcuse(condition);
        conditions.put(condition.getConditionName(), condition.name());
        return new ExcuseResult(excuse, conditions);
    }

    @Override
    public ExcuseSource getSource() {
        return ExcuseSource.TIME_BASED;
    }
}