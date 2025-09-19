package com.epam.conference.excuses.contributor;

import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.enums.ExcuseCategory;

import java.util.Set;

public interface ExcuseContributor {

    void contribute(ExcuseContext context);

    Set<ExcuseCategory> getSupportedCategories();
}