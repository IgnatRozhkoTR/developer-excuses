package com.epam.conference.excuses.contributor.impl;

import com.epam.conference.excuses.config.properties.ExcusePoolProperties;
import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.contributor.BaseExcuseContributor;
import com.epam.conference.excuses.enums.CoffeeLevel;
import com.epam.conference.excuses.enums.ExcuseCategory;
import com.epam.conference.excuses.enums.ExcuseSource;
import com.epam.conference.excuses.service.ExcusePoolService;
import com.epam.conference.excuses.service.RandomService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.epam.conference.excuses.enums.CoffeeLevel.EMPTY;
import static com.epam.conference.excuses.enums.CoffeeLevel.FULL;
import static com.epam.conference.excuses.enums.ExcuseCategory.*;

@Slf4j
@Component
@Order(40)
@RequiredArgsConstructor
public class CoffeeExcuseContributor extends BaseExcuseContributor {

    private final ExcusePoolService poolService;
    private final ExcusePoolProperties poolProperties;
    private final RandomService randomService;

    @Override
    public void contribute(ExcuseContext context) {
        try {
            CoffeeLevel coffeeLevel = determineCoffeeLevel();
            Map<String, String> conditions = buildConditionsMap(coffeeLevel);
            String excuse = getExcuseForCoffeeLevel(coffeeLevel);

            if (excuse != null) {
                ExcuseCategory category = context.getRequestedCategory();
                boolean isRelevant = isRelevantForCategory(category);
                context.addExcuse(excuse, ExcuseSource.COFFEE, isRelevant);
            }
            context.addConditions(conditions);

        } catch (Exception e) {
            log.error("Error resolving coffee excuse", e);
            context.addConditions(Map.of());
        }
    }

    @Override
    public Set<ExcuseCategory> getSupportedCategories() {
        return Set.of(BUG, DEADLINE, MEETING);
    }

    private CoffeeLevel determineCoffeeLevel() {
        CoffeeLevel[] levels = CoffeeLevel.values();
        return randomService.getRandomElement(levels);
    }

    private String getExcuseForCoffeeLevel(CoffeeLevel coffeeLevel) {
        if (coffeeLevel == EMPTY || coffeeLevel == FULL) {
            List<String> excuseList = poolProperties.getByCoffee(coffeeLevel);
            if (!excuseList.isEmpty()) {
                return randomService.getRandomElement(excuseList);
            }
        }
        return null;
    }

    private Map<String, String> buildConditionsMap(CoffeeLevel coffeeLevel) {
        Map<String, String> conditions = new HashMap<>();
        conditions.put(coffeeLevel.getConditionName(), coffeeLevel.name());
        return conditions;
    }

    private boolean isRelevantForCategory(ExcuseCategory category) {
        return category == BUG || category == DEADLINE || category == MEETING;
    }
}