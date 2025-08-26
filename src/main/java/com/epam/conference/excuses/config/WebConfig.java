package com.epam.conference.excuses.config;

import com.epam.conference.excuses.enums.ExcuseCategory;
import jakarta.annotation.Nonnull;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(new StringToExcuseCategoryConverter());
    }

    public static class StringToExcuseCategoryConverter implements Converter<String, ExcuseCategory> {
        @Override
        public ExcuseCategory convert(@Nonnull String source) {
            return ExcuseCategory.valueOf(source.toUpperCase());
        }
    }
}