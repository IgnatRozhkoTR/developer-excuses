package com.epam.conference.excuses.context;

import com.epam.conference.excuses.enums.ExcuseCategory;
import com.epam.conference.excuses.enums.ExcuseSource;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExcuseContext {
    private ExcuseCategory requestedCategory;
    private String language = "English";
    
    private List<ExcuseEntry> excuses = new ArrayList<>();
    private Map<String, String> conditions = new HashMap<>();
    
    public void addExcuse(String excuse, ExcuseSource source) {
        excuses.add(new ExcuseEntry(excuse, source, false));
    }
    
    public void addExcuse(String excuse, ExcuseSource source, boolean categoryMatching) {
        excuses.add(new ExcuseEntry(excuse, source, categoryMatching));
    }
    
    public void addConditions(Map<String, String> conditions) {
        this.conditions.putAll(conditions);
    }

    public record ExcuseEntry(String excuse, ExcuseSource source, boolean categoryMatching) {}
}