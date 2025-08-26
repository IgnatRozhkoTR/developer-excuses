package com.epam.conference.excuses.service.impl;

import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.context.ExcuseContext.ExcuseEntry;
import com.epam.conference.excuses.dto.ExcuseResponse;
import com.epam.conference.excuses.enums.ExcuseCategory;
import com.epam.conference.excuses.service.ExcuseContextService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

import java.util.stream.Collectors;

@Slf4j
@Service
public class ExcuseContextServiceImpl implements ExcuseContextService {

    @Override
    public ExcuseResponse buildResponse(ExcuseContext context) {
        String selectedExcuse = selectBestExcuse(context);
        List<String> alternativeExcuses = getAlternativeExcuses(context, selectedExcuse);
        ExcuseCategory category = context.getRequestedCategory() != null
                ? context.getRequestedCategory()
                : ExcuseCategory.GENERAL;

        Map<String, List<String>> conditionsForResponse = context.getConditions().entrySet().stream()
                .collect(Collectors.toMap(
                    Map.Entry::getKey,
                    entry -> List.of(entry.getValue()),
                    (existing, replacement) -> existing,
                    TreeMap::new
                ));

        return ExcuseResponse.builder()
                             .excuse(selectedExcuse)
                             .category(category)
                             .conditions(conditionsForResponse)
                             .alternativeExcuses(alternativeExcuses)
                             .build();
    }

    private String selectBestExcuse(ExcuseContext context) {
        List<ExcuseEntry> excuses = context.getExcuses();
        if (excuses.isEmpty()) {
            return "Technical difficulties prevented excuse generation";
        }

    return excuses.getLast().excuse();
    }

    private List<String> getAlternativeExcuses(ExcuseContext context, String selectedExcuse) {
        List<ExcuseEntry> excuses = context.getExcuses();
        if (excuses.isEmpty()) {
            return List.of();
        }

        return excuses.stream()
                      .map(ExcuseEntry::excuse)
                      .filter(Objects::nonNull)
                      .filter(excuse -> !excuse.equals(selectedExcuse))
                      .toList();
    }


}