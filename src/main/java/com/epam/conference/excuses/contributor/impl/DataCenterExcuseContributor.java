package com.epam.conference.excuses.contributor.impl;

import com.epam.conference.excuses.client.DataCenterClient;
import com.epam.conference.excuses.config.properties.DataCenterProperties;
import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.contributor.ExcuseContributor;
import com.epam.conference.excuses.enums.DataCenterStatus;
import com.epam.conference.excuses.enums.ExcuseCategory;
import com.epam.conference.excuses.enums.ExcuseSource;
import com.epam.conference.excuses.service.ExcusePoolService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.*;

@Slf4j
@Component
@Order(50)
@RequiredArgsConstructor
public class DataCenterExcuseContributor implements ExcuseContributor {

    private final DataCenterClient dataCenterClient;
    private final ExcusePoolService excusePoolService;
    private final DataCenterProperties dataCenterProperties;

    @Override
    public void contribute(ExcuseContext context) {
        try {
            List<String> regions = dataCenterProperties.regions();
            Map<String, DataCenterStatus> regionStatuses = dataCenterClient.getDataCenterStatuses(regions);
            
            Map<String, String> conditions = buildDataCenterConditionsMap(regionStatuses);
            context.addConditions(conditions);
            
            Optional<Map.Entry<String, DataCenterStatus>> worstStatus = findWorstStatus(regionStatuses);
            if (worstStatus.isPresent() && worstStatus.get().getValue().hasIssues()) {
                String region = worstStatus.get().getKey();
                DataCenterStatus status = worstStatus.get().getValue();
                String excuse = excusePoolService.getDataCenterExcuse(status).formatted(region);
                
                if (excuse != null) {
                    ExcuseCategory category = context.getRequestedCategory();
                    boolean isRelevant = getSupportedCategories().contains(category);
                    context.addExcuse(excuse, ExcuseSource.DATACENTER, isRelevant);
                }
            }
        } catch (Exception e) {
            log.error("Error resolving datacenter excuse", e);
        }
    }

    @Override
    public Set<ExcuseCategory> getSupportedCategories() {
        return Set.of(ExcuseCategory.DEPLOYMENT, ExcuseCategory.BUG, ExcuseCategory.GENERAL);
    }

    private Map<String, String> buildDataCenterConditionsMap(Map<String, DataCenterStatus> regionStatuses) {
        Map<String, String> conditions = new HashMap<>();
        for (Map.Entry<String, DataCenterStatus> entry : regionStatuses.entrySet()) {
            String key = "DataCenter_" + entry.getKey().replace(" ", "_");
            conditions.put(key, entry.getValue().name());
        }
        return conditions;
    }

    private Optional<Map.Entry<String, DataCenterStatus>> findWorstStatus(Map<String, DataCenterStatus> regionStatuses) {
        return regionStatuses.entrySet()
                .stream()
                .max(Comparator.comparingInt(e -> e.getValue().ordinal()));
    }
}