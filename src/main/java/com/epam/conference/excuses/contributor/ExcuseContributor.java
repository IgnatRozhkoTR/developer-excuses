package com.epam.conference.excuses.contributor;

import com.epam.conference.excuses.context.ExcuseContext;

public interface ExcuseContributor {
    void contribute(ExcuseContext context);
    
    default int getPriority() {
        return 50;
    }
}