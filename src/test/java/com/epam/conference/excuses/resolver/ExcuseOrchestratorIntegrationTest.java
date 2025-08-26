package com.epam.conference.excuses.resolver;

import com.epam.conference.excuses.client.GitHubStatusClient;
import com.epam.conference.excuses.client.WeatherApiClient;
import com.epam.conference.excuses.dto.ExcuseResponse;
import com.epam.conference.excuses.model.ExcuseCategory;
import com.epam.conference.excuses.model.GitHubStatus;
import com.epam.conference.excuses.model.WeatherCondition;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
class ExcuseOrchestratorIntegrationTest {

    @Autowired
    private ExcuseOrchestrator excuseOrchestrator;

    @MockBean
    private WeatherApiClient weatherApiClient;

    @MockBean
    private GitHubStatusClient gitHubStatusClient;

    @Test
    void shouldResolveExcuseWithMultipleContributors() {
        when(weatherApiClient.getWeatherCondition("Almaty")).thenReturn(WeatherCondition.RAIN);
        when(gitHubStatusClient.getGitHubStatus()).thenReturn(GitHubStatus.DEGRADED);

        ExcuseResponse response = excuseOrchestrator.resolve(ExcuseCategory.DEPLOYMENT);

        assertThat(response).isNotNull();
        assertThat(response.getExcuse()).isNotBlank();
        assertThat(response.getCategory()).isEqualTo(ExcuseCategory.DEPLOYMENT);
        assertThat(response.getConditions()).isNotEmpty();
        assertThat(response.getConditions()).containsKey("weather");
        assertThat(response.getConditions()).containsKey("github_status");
    }

    @Test
    void shouldHandleContributorFailuresGracefully() {
        when(weatherApiClient.getWeatherCondition("Almaty")).thenThrow(new RuntimeException("Weather service down"));
        when(gitHubStatusClient.getGitHubStatus()).thenReturn(GitHubStatus.OPERATIONAL);

        ExcuseResponse response = excuseOrchestrator.resolve(ExcuseCategory.BUG);

        assertThat(response).isNotNull();
        assertThat(response.getExcuse()).isNotBlank();
        assertThat(response.getCategory()).isEqualTo(ExcuseCategory.BUG);
        assertThat(response.getTimestamp()).isNotNull();
    }

    @Test
    void shouldResolveWithoutCategoryAndSelectRandomly() {
        when(weatherApiClient.getWeatherCondition("Almaty")).thenReturn(WeatherCondition.CLEAR);
        when(gitHubStatusClient.getGitHubStatus()).thenReturn(GitHubStatus.OPERATIONAL);

        ExcuseResponse response = excuseOrchestrator.resolve(null);

        assertThat(response).isNotNull();
        assertThat(response.getExcuse()).isNotBlank();
        assertThat(response.getCategory()).isNotNull();
        assertThat(response.getTimestamp()).isNotNull();
    }

    @Test
    void shouldIncludeTimeBasedConditions() {
        when(weatherApiClient.getWeatherCondition("Almaty")).thenReturn(WeatherCondition.CLEAR);
        when(gitHubStatusClient.getGitHubStatus()).thenReturn(GitHubStatus.OPERATIONAL);

        ExcuseResponse response = excuseOrchestrator.resolve(ExcuseCategory.MEETING);

        assertThat(response).isNotNull();
        assertThat(response.getConditions()).isNotEmpty();
        assertThat(response.getConditions()).containsKey("day_type");
    }

    @Test
    void shouldIncludeCoffeeRelatedConditions() {
        when(weatherApiClient.getWeatherCondition("Almaty")).thenReturn(WeatherCondition.CLEAR);
        when(gitHubStatusClient.getGitHubStatus()).thenReturn(GitHubStatus.OPERATIONAL);

        ExcuseResponse response = excuseOrchestrator.resolve(ExcuseCategory.GENERAL);

        assertThat(response).isNotNull();
        assertThat(response.getConditions()).isNotEmpty();
        assertThat(response.getConditions()).containsKey("coffee_level");
    }
}