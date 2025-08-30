package com.epam.conference.excuses.contributor.impl;

import com.epam.conference.excuses.config.properties.ExcusePoolProperties;
import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.contributor.ExcuseContributor;
import com.epam.conference.excuses.enums.CoffeeLevel;
import com.epam.conference.excuses.enums.ExcuseCategory;
import com.epam.conference.excuses.enums.ExcuseSource;
import com.epam.conference.excuses.service.RandomService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.*;

import static com.epam.conference.excuses.enums.CoffeeLevel.EMPTY;

@Slf4j
@Component
@Order(40)
@RequiredArgsConstructor
public class CoffeeExcuseContributor implements ExcuseContributor {

    private final ExcusePoolProperties excusePoolProperties;
    private final RandomService randomService;

    @Override
    public void contribute(ExcuseContext context) {
        try {
            CoffeeLevel coffeeLevel = determineCoffeeLevel();
            
            Map<String, String> conditions = new HashMap<>();
            conditions.put(coffeeLevel.getConditionName(), coffeeLevel.name());
            
            String excuse = generateCoffeeExcuse(coffeeLevel);
            
            if (excuse != null) {
                ExcuseCategory category = context.getRequestedCategory();
                boolean isRelevant = category == ExcuseCategory.BUG || 
                                   category == ExcuseCategory.DEADLINE || 
                                   category == ExcuseCategory.MEETING;
                context.addExcuse(excuse, ExcuseSource.COFFEE, isRelevant);
            }
            context.addConditions(conditions);
            
        } catch (Exception e) {
            log.error("Error resolving coffee excuse", e);
            Map<String, String> emptyConditions = Collections.emptyMap();
            context.addConditions(emptyConditions);
        }
    }

    @Override
    public Set<ExcuseCategory> getSupportedCategories() {
        return Set.of(ExcuseCategory.BUG, ExcuseCategory.DEADLINE, ExcuseCategory.MEETING);
    }

    private CoffeeLevel determineCoffeeLevel() {
        return randomService.getRandomElement(CoffeeLevel.values());
    }

    private String generateCoffeeExcuse(CoffeeLevel coffeeLevel) {
        if (coffeeLevel == EMPTY || coffeeLevel == CoffeeLevel.FULL) {
            List<String> excuseList = excusePoolProperties.getByCoffee(coffeeLevel);
            if (!excuseList.isEmpty()) {
                return randomService.getRandomElement(excuseList);
            }
        }
        return null;
    }
}