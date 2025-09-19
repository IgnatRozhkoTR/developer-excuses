package com.epam.conference.excuses.service.impl;

import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.contributor.ExcuseContributor;
import com.epam.conference.excuses.dto.ExcuseResponse;
import com.epam.conference.excuses.enums.ExcuseCategory;
import com.epam.conference.excuses.service.ExcuseContextService;
import com.epam.conference.excuses.service.ExcuseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExcuseServiceImpl implements ExcuseService {

    private final List<ExcuseContributor> contributors;
    private final ExcuseContextService contextService;

    @Override
    public ExcuseResponse generateExcuse(ExcuseCategory requestedCategory) {
        ExcuseContext context = new ExcuseContext();
        context.setRequestedCategory(requestedCategory);

        for (ExcuseContributor contributor : contributors) {
            try {
                contributor.contribute(context);
            } catch (Exception e) {
                log.error("Error in contributor: {}", contributor.getClass().getSimpleName(), e);
            }
        }

        return contextService.buildResponse(context);
    }
}