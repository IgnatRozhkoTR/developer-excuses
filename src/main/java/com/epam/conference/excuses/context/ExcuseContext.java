package com.epam.conference.excuses.context;

import com.epam.conference.excuses.model.ExcuseCategory;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExcuseContext {
    private ExcuseCategory requestedCategory;
    
    private List<ExcuseEntry> excuses = new ArrayList<>();
    private Map<String, Object> conditions = new HashMap<>();
    
    public void addExcuse(String excuse, String source, int priority) {
        excuses.add(new ExcuseEntry(excuse, source, priority));
    }
    
    public void addCondition(String key, Object value) {
        conditions.put(key, value);
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExcuseEntry {
        private String excuse;
        private String source;
        private int priority;
    }
}