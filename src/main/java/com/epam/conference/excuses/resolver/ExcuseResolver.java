package com.epam.conference.excuses.resolver;

import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.dto.ExcuseResult;
import com.epam.conference.excuses.enums.ExcuseSource;

public interface ExcuseResolver {
    ExcuseResult resolve(ExcuseContext context);
    ExcuseSource getSource();
}