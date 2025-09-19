package com.epam.conference.excuses.contributor;

import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.enums.ExcuseCategory;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public abstract class BaseExcuseContributor implements ExcuseContributor {

    @Override
    public abstract void contribute(ExcuseContext context);

    @Override
    public abstract Set<ExcuseCategory> getSupportedCategories();

    protected boolean isCategoryRelevant(ExcuseContext context) {
        if (context.getRequestedCategory() == null) {
            return true;
        }
        return getSupportedCategories().contains(context.getRequestedCategory());
    }

    protected boolean shouldSkipContribution(ExcuseContext context) {
        return !isCategoryRelevant(context);
    }
}