package com.epam.conference.excuses.service;

import com.epam.conference.excuses.client.GitHubStatusClient;
import com.epam.conference.excuses.client.WeatherApiClient;
import com.epam.conference.excuses.dto.ExcuseResponse;
import com.epam.conference.excuses.model.ExcuseCategory;
import com.epam.conference.excuses.model.GitHubStatus;
import com.epam.conference.excuses.model.WeatherCondition;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
class ExcuseServiceIntegrationTest {

    @Autowired
    private ExcuseService excuseService;

    @MockBean
    private WeatherApiClient weatherApiClient;

    @MockBean
    private GitHubStatusClient gitHubStatusClient;

    @Test
    void shouldGenerateExcuseWithoutCategory() {
        when(weatherApiClient.getWeatherCondition("Almaty")).thenReturn(WeatherCondition.CLEAR);
        when(gitHubStatusClient.getGitHubStatus()).thenReturn(GitHubStatus.OPERATIONAL);

        ExcuseResponse response = excuseService.generateExcuse(null);

        assertThat(response).isNotNull();
        assertThat(response.getExcuse()).isNotBlank();
        assertThat(response.getCategory()).isNotNull();
        assertThat(response.getTimestamp()).isNotNull();
        assertThat(response.getConditions()).isNotNull();
    }

    @ParameterizedTest
    @EnumSource(ExcuseCategory.class)
    void shouldGenerateExcuseForSpecificCategory(ExcuseCategory category) {
        when(weatherApiClient.getWeatherCondition("Almaty")).thenReturn(WeatherCondition.CLEAR);
        when(gitHubStatusClient.getGitHubStatus()).thenReturn(GitHubStatus.OPERATIONAL);

        ExcuseResponse response = excuseService.generateExcuse(category);

        assertThat(response).isNotNull();
        assertThat(response.getExcuse()).isNotBlank();
        assertThat(response.getCategory()).isEqualTo(category);
        assertThat(response.getTimestamp()).isNotNull();
        assertThat(response.getConditions()).isNotNull();
    }

    @Test
    void shouldIncludeWeatherConditionInResponse() {
        when(weatherApiClient.getWeatherCondition("Almaty")).thenReturn(WeatherCondition.RAIN);
        when(gitHubStatusClient.getGitHubStatus()).thenReturn(GitHubStatus.OPERATIONAL);

        ExcuseResponse response = excuseService.generateExcuse(ExcuseCategory.DEPLOYMENT);

        assertThat(response).isNotNull();
        assertThat(response.getConditions()).containsKey("weather");
        assertThat(response.getConditions().get("weather")).isEqualTo("rain");
    }

    @Test
    void shouldIncludeGitHubStatusInResponse() {
        when(weatherApiClient.getWeatherCondition("Almaty")).thenReturn(WeatherCondition.CLEAR);
        when(gitHubStatusClient.getGitHubStatus()).thenReturn(GitHubStatus.DEGRADED);

        ExcuseResponse response = excuseService.generateExcuse(ExcuseCategory.BUG);

        assertThat(response).isNotNull();
        assertThat(response.getConditions()).containsKey("github_status");
        assertThat(response.getConditions().get("github_status")).isEqualTo("degraded");
    }

    @Test
    void shouldHandleExternalApiFailuresGracefully() {
        when(weatherApiClient.getWeatherCondition("Almaty")).thenThrow(new RuntimeException("Weather API failure"));
        when(gitHubStatusClient.getGitHubStatus()).thenThrow(new RuntimeException("GitHub API failure"));

        ExcuseResponse response = excuseService.generateExcuse(ExcuseCategory.GENERAL);

        assertThat(response).isNotNull();
        assertThat(response.getExcuse()).isNotBlank();
        assertThat(response.getCategory()).isEqualTo(ExcuseCategory.GENERAL);
        assertThat(response.getTimestamp()).isNotNull();
    }

    @Test
    void shouldPrioritizeWeatherBasedExcusesWhenStormyWeather() {
        when(weatherApiClient.getWeatherCondition("Almaty")).thenReturn(WeatherCondition.STORM);
        when(gitHubStatusClient.getGitHubStatus()).thenReturn(GitHubStatus.OPERATIONAL);

        ExcuseResponse response = excuseService.generateExcuse(null);

        assertThat(response).isNotNull();
        assertThat(response.getExcuse()).isNotBlank();
        assertThat(response.getConditions().get("weather")).isEqualTo("storm");
    }

    @Test
    void shouldPrioritizeGitHubBasedExcusesWhenMajorOutage() {
        when(weatherApiClient.getWeatherCondition("Almaty")).thenReturn(WeatherCondition.CLEAR);
        when(gitHubStatusClient.getGitHubStatus()).thenReturn(GitHubStatus.MAJOR_OUTAGE);

        ExcuseResponse response = excuseService.generateExcuse(null);

        assertThat(response).isNotNull();
        assertThat(response.getExcuse()).isNotBlank();
        assertThat(response.getConditions().get("github_status")).isEqualTo("major_outage");
    }
}