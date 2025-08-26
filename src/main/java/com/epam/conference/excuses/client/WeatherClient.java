package com.epam.conference.excuses.client;

import com.epam.conference.excuses.enums.WeatherCondition;

public interface WeatherClient {
    WeatherCondition getWeatherCondition(String city);
}