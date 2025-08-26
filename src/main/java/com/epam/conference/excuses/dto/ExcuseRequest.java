package com.epam.conference.excuses.dto;

import com.epam.conference.excuses.model.ExcuseCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExcuseRequest {
    private ExcuseCategory category;
    private boolean demoMode;
}