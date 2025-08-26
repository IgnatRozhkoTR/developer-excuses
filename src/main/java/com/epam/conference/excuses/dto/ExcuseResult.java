package com.epam.conference.excuses.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

import java.util.Collections;
import java.util.Map;

import static io.micrometer.common.util.StringUtils.isNotEmpty;

public record ExcuseResult(
    @Nullable String excuse,
    @Nonnull Map<String, String> conditions
) {
    public ExcuseResult {
        if (conditions == null) {
            conditions = Collections.emptyMap();
        }
    }

    public boolean hasExcuse() {
        return isNotEmpty(excuse);
    }
}