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
        List<ExcuseEntry> excuses = context.getExcuses();
        String selectedExcuse = selectPrimaryExcuse(excuses);
        List<String> alternativeExcuses = buildAlternativeExcuses(excuses, selectedExcuse);
        ExcuseCategory category = determineCategory(context);
        Map<String, List<String>> conditionsForResponse = buildConditionsMap(context.getConditions());

        return ExcuseResponse.builder()
                             .excuse(selectedExcuse)
                             .category(category)
                             .conditions(conditionsForResponse)
                             .alternativeExcuses(alternativeExcuses)
                             .build();
    }

    private List<String> buildAlternativeExcuses(List<ExcuseEntry> excuses, String primaryExcuse) {
        return excuses.stream()
                      .map(ExcuseEntry::excuse)
                      .filter(Objects::nonNull)
                      .filter(excuse -> !excuse.equals(primaryExcuse))
                      .toList();
    }

    private ExcuseCategory determineCategory(ExcuseContext context) {
        return context.getRequestedCategory() != null
                ? context.getRequestedCategory()
                : ExcuseCategory.GENERAL;
    }

    private Map<String, List<String>> buildConditionsMap(Map<String, String> conditions) {
        return conditions.entrySet().stream()
                .collect(Collectors.toMap(
                    Map.Entry::getKey,
                    entry -> List.of(entry.getValue()),
                    (existing, replacement) -> existing,
                    TreeMap::new
                ));
    }

    private String selectPrimaryExcuse(List<ExcuseEntry> excuses) {
        if (excuses.isEmpty()) {
            return "Technical difficulties prevented excuse generation";
        }
        
        List<ExcuseEntry> categoryMatchingExcuses = excuses.stream()
            .filter(ExcuseEntry::categoryMatching)
            .toList();
        
        if (!categoryMatchingExcuses.isEmpty()) {
            return categoryMatchingExcuses.getLast().excuse();
        }
        
        return excuses.getLast().excuse();
    }

}