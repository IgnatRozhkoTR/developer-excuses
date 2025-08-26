package com.epam.conference.excuses.service;

import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.context.ExcuseContext.ExcuseEntry;
import com.epam.conference.excuses.dto.ExcuseResponse;
import com.epam.conference.excuses.model.ExcuseCategory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

import static java.util.Comparator.comparing;

@Slf4j
@Service
public class ExcuseContextService {

    public ExcuseResponse buildResponse(ExcuseContext context) {
        String selectedExcuse = selectBestExcuse(context);
        ExcuseCategory category = context.getRequestedCategory() != null
                ? context.getRequestedCategory()
                : ExcuseCategory.GENERAL;

        return ExcuseResponse.builder()
                             .excuse(selectedExcuse)
                             .category(category)
                             .conditions(context.getConditions())
                             .timestamp(LocalDateTime.now())
                             .build();
    }

    private String selectBestExcuse(ExcuseContext context) {
        if (context.getExcuses() == null || context.getExcuses()
                                                   .isEmpty()) {
            return "Technical difficulties prevented excuse generation";
        }

        return context.getExcuses()
                      .stream()
                      .max(comparing(ExcuseEntry::getPriority))
                      .map(ExcuseEntry::getExcuse)
                      .orElse("Technical difficulties prevented excuse generation");
    }

}