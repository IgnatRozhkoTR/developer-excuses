package com.epam.conference.excuses.config;

import com.epam.conference.excuses.model.ExcuseCategory;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class StringToExcuseCategoryConverter implements Converter<String, ExcuseCategory> {

    @Override
    public ExcuseCategory convert(String source) {
        if (source == null || source.isEmpty()) {
            return null;
        }
        
        for (ExcuseCategory category : ExcuseCategory.values()) {
            if (category.getValue().equalsIgnoreCase(source)) {
                return category;
            }
        }
        
        throw new IllegalArgumentException("No enum constant for value: " + source);
    }
}