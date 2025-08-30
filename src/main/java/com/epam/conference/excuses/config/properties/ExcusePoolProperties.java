package com.epam.conference.excuses.config.properties;

import com.epam.conference.excuses.enums.CoffeeLevel;
import com.epam.conference.excuses.enums.DataCenterStatus;
import com.epam.conference.excuses.enums.ExcuseCategory;
import com.epam.conference.excuses.enums.GitHubStatus;
import com.epam.conference.excuses.enums.SolarActivityLevel;
import com.epam.conference.excuses.enums.TimeCondition;
import com.epam.conference.excuses.enums.WeatherCondition;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;
import java.util.Map;

@ConfigurationProperties(prefix = "excuses.pools")
public record ExcusePoolProperties(
    Map<ExcuseCategory, List<String>> category,
    Map<WeatherCondition, List<String>> weather,
    Map<GitHubStatus, List<String>> github,
    Map<CoffeeLevel, List<String>> coffee,
    Map<TimeCondition, List<String>> time,
    Map<SolarActivityLevel, List<String>> solar,
    Map<DataCenterStatus, List<String>> datacenter,
    GenAIProperties generation
) {
    public List<String> getByCategory(ExcuseCategory category) {
        return this.category().get(category);
    }

    public List<String> getByWeather(WeatherCondition weather) {
        return this.weather().get(weather);
    }

    public List<String> getByGitHub(GitHubStatus status) {
        return this.github().get(status);
    }
    
    public List<String> getByTime(TimeCondition condition) {
        return this.time().get(condition);
    }

    public List<String> getByCoffee(CoffeeLevel level) {
        return this.coffee().get(level);
    }
    
    public List<String> getBySolar(SolarActivityLevel level) {
        return this.solar().get(level);
    }

    public List<String> getByDataCenter(DataCenterStatus status) {
        return this.datacenter().get(status);
    }
}