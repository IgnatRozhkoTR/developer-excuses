package com.epam.conference.excuses.contributor.impl;

import com.epam.conference.excuses.contributor.BaseExcuseContributor;
import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.enums.ExcuseCategory;
import com.epam.conference.excuses.enums.ExcuseSource;
import com.epam.conference.excuses.service.ExcusePoolService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Set;

@Slf4j
@Component
@Order(50)
@RequiredArgsConstructor
public class DefaultExcuseContributor extends BaseExcuseContributor {

    private final ExcusePoolService poolService;

    @Override
    public void contribute(ExcuseContext context) {
        try {
            ExcuseCategory effectiveCategory = determineEffectiveCategory(context);
            String excuse = generateExcuseForCategory(effectiveCategory);

            context.addExcuse(excuse, ExcuseSource.DEFAULT, true);
        } catch (Exception e) {
            log.error("Error resolving default excuse", e);
        }
    }

    @Override
    public Set<ExcuseCategory> getSupportedCategories() {
        return Set.of(ExcuseCategory.values());
    }

    private ExcuseCategory determineEffectiveCategory(ExcuseContext context) {
        return context.getRequestedCategory() != null
            ? context.getRequestedCategory()
            : ExcuseCategory.GENERAL;
    }

    private String generateExcuseForCategory(ExcuseCategory category) {
        return poolService.getRandomExcuse(category);
    }
}