package com.epam.conference.excuses.resolver;

import com.epam.conference.excuses.config.properties.ExcusePoolProperties;
import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.dto.ExcuseResult;
import com.epam.conference.excuses.enums.CoffeeLevel;
import com.epam.conference.excuses.enums.ExcuseSource;
import com.epam.conference.excuses.service.RandomService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static com.epam.conference.excuses.enums.CoffeeLevel.EMPTY;

@Slf4j
@Component
@Order(4)
@RequiredArgsConstructor
public class CoffeeExcuseResolver implements ExcuseResolver {

    private final RandomService randomService;
    private final ExcusePoolProperties excusePoolProperties;
    
    @Override
    public ExcuseResult resolve(ExcuseContext context) {
        try {
            CoffeeLevel coffeeLevel = determineCoffeeLevel();
            Map<String, String> conditions = Map.of(coffeeLevel.getConditionName(), coffeeLevel.name());
            String excuse = generateExcuse(coffeeLevel);
            
            return new ExcuseResult(excuse, conditions);
                    
        } catch (Exception e) {
            log.error("Error resolving coffee excuse", e);
            return new ExcuseResult(null, Collections.emptyMap());
        }
    }
    
    private CoffeeLevel determineCoffeeLevel() {
        return randomService.getRandomElement(CoffeeLevel.values());
    }
    
    private String generateExcuse(CoffeeLevel coffeeLevel) {
        if (coffeeLevel == EMPTY || coffeeLevel == CoffeeLevel.FULL) {
            List<String> excuses = excusePoolProperties.getByCoffee(coffeeLevel);
            return randomService.getRandomElement(excuses);
        }
        return null;
    }
    
    @Override
    public ExcuseSource getSource() {
        return ExcuseSource.COFFEE;
    }
}