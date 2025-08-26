package com.epam.conference.excuses.service;

import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.dto.ExcuseResponse;

public interface ExcuseContextService {
    ExcuseResponse buildResponse(ExcuseContext context);
}