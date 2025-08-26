package com.epam.conference.excuses.contributor;

import com.epam.conference.excuses.model.CoffeeLevel;
import com.epam.conference.excuses.config.ExcusePoolProperties;
import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.service.RandomService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.epam.conference.excuses.model.CoffeeLevel.EMPTY;

@Slf4j
@Component
@RequiredArgsConstructor
public class CoffeeExcuseContributor implements ExcuseContributor {
    
    
    private final RandomService randomService;
    private final ExcusePoolProperties excusePoolProperties;
    
    @Override
    public void contribute(ExcuseContext context) {
        try {
            CoffeeLevel coffeeLevel = randomService.getRandomElement(CoffeeLevel.values());
            
            context.addCondition("coffee_level", coffeeLevel);
            
            if (coffeeLevel == EMPTY) {
                List<String> excuses = excusePoolProperties.getCoffee().get(EMPTY.getValue());
                String excuse = randomService.getRandomElement(excuses);
                context.addExcuse(excuse, "coffee", getPriority());
            }
            
        } catch (Exception e) {
            log.error("Error contributing coffee data to excuse context", e);
        }
    }
    
    
    @Override
    public int getPriority() {
        return 60;
    }
}