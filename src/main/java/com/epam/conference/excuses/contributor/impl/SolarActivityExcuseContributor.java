package com.epam.conference.excuses.contributor.impl;

import com.epam.conference.excuses.client.SolarActivityClient;
import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.contributor.ExcuseContributor;
import com.epam.conference.excuses.enums.ExcuseCategory;
import com.epam.conference.excuses.enums.ExcuseSource;
import com.epam.conference.excuses.enums.SolarActivityLevel;
import com.epam.conference.excuses.service.ExcusePoolService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

@Slf4j
@Component
@Order(30)
@RequiredArgsConstructor
public class SolarActivityExcuseContributor implements ExcuseContributor {

    private final SolarActivityClient solarActivityClient;
    private final ExcusePoolService excusePoolService;

    @Override
    public void contribute(ExcuseContext context) {
        try {
            SolarActivityLevel activityLevel = solarActivityClient.getSolarActivityLevel();
            Map<String, String> conditions = Map.of(activityLevel.getConditionName(), activityLevel.name());
            context.addConditions(conditions);
            
            if (activityLevel.isActive()) {
                String excuse = excusePoolService.getSolarExcuse(activityLevel);
                if (excuse != null) {
                    ExcuseCategory category = context.getRequestedCategory();
                    boolean isRelevant = getSupportedCategories().contains(category);
                    context.addExcuse(excuse, ExcuseSource.SOLAR, isRelevant);
                }
            }
        } catch (Exception e) {
            log.error("Error resolving solar activity excuse", e);
        }
    }

    @Override
    public Set<ExcuseCategory> getSupportedCategories() {
        return Set.of(ExcuseCategory.DEPLOYMENT, ExcuseCategory.BUG, ExcuseCategory.GENERAL);
    }
}