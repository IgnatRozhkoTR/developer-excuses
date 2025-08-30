package com.epam.conference.excuses.service;

import com.epam.conference.excuses.enums.DataCenterStatus;
import com.epam.conference.excuses.enums.ExcuseCategory;
import com.epam.conference.excuses.enums.GitHubStatus;
import com.epam.conference.excuses.enums.SolarActivityLevel;
import com.epam.conference.excuses.enums.TimeCondition;
import com.epam.conference.excuses.enums.WeatherCondition;

public interface ExcusePoolService {
    String getRandomExcuse(ExcuseCategory category);
    String getWeatherExcuse(WeatherCondition condition);
    String getGitHubExcuse(GitHubStatus status);
    String getTimeExcuse(TimeCondition condition);
    String getSolarExcuse(SolarActivityLevel level);
    String getDataCenterExcuse(DataCenterStatus status);
}