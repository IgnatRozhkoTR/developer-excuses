package com.epam.conference.excuses.service;

import com.epam.conference.excuses.dto.ExcuseResponse;
import com.epam.conference.excuses.enums.ExcuseCategory;

public interface ExcuseService {
    ExcuseResponse generateExcuse(ExcuseCategory requestedCategory, String language);
}