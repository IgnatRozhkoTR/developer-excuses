package com.epam.conference.excuses.controller;

import com.epam.conference.excuses.client.GitHubClient;
import com.epam.conference.excuses.client.WeatherClient;
import com.epam.conference.excuses.enums.ExcuseCategory;
import com.epam.conference.excuses.enums.GitHubStatus;
import com.epam.conference.excuses.enums.WeatherCondition;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ExcuseControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private WeatherClient weatherClient;

    @MockBean
    private GitHubClient gitHubClient;

    @Test
    void shouldReturnExcuseWithoutCategory() throws Exception {
        when(weatherClient.getWeatherCondition("Almaty")).thenReturn(WeatherCondition.CLEAR);
        when(gitHubClient.getGitHubStatus()).thenReturn(GitHubStatus.OPERATIONAL);

        MvcResult result = mockMvc.perform(get("/api/v1/excuses")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$.excuse").exists())
                .andExpect(jsonPath("$.excuse").isString())
                .andExpect(jsonPath("$.category").exists())
                .andExpect(jsonPath("$.conditions").exists())
                .andExpect(jsonPath("$.alternativeExcuses").exists())
                .andExpect(jsonPath("$.alternativeExcuses").isArray())
                .andReturn();

        String responseJson = result.getResponse().getContentAsString();
        assertThat(responseJson).contains("excuse", "category", "conditions", "alternativeExcuses");
    }

    @ParameterizedTest
    @EnumSource(ExcuseCategory.class)
    void shouldReturnExcuseForSpecificCategory(ExcuseCategory category) throws Exception {
        when(weatherClient.getWeatherCondition("Almaty")).thenReturn(WeatherCondition.CLEAR);
        when(gitHubClient.getGitHubStatus()).thenReturn(GitHubStatus.OPERATIONAL);

        MvcResult result = mockMvc.perform(get("/api/v1/excuses")
                        .param("category", category.name())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$.excuse").exists())
                .andExpect(jsonPath("$.excuse").isString())
                .andExpect(jsonPath("$.category").value(category.name()))
                .andExpect(jsonPath("$.conditions").exists())
                .andExpect(jsonPath("$.alternativeExcuses").exists())
                .andExpect(jsonPath("$.alternativeExcuses").isArray())
                .andReturn();

        String responseJson = result.getResponse().getContentAsString();
        assertThat(responseJson).isNotBlank()
                                .contains("\"category\":\"" + category.name() + "\"");
    }

    @Test
    void shouldReturnExcuseWhenWeatherIsRainy() throws Exception {
        when(weatherClient.getWeatherCondition("Almaty")).thenReturn(WeatherCondition.RAIN);
        when(gitHubClient.getGitHubStatus()).thenReturn(GitHubStatus.OPERATIONAL);

        mockMvc.perform(get("/api/v1/excuses")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.excuse").exists())
                .andExpect(jsonPath("$.category").exists())
                .andExpect(jsonPath("$.conditions").exists())
;
    }

    @Test
    void shouldReturnExcuseWhenWeatherIsStormy() throws Exception {
        when(weatherClient.getWeatherCondition("Almaty")).thenReturn(WeatherCondition.STORM);
        when(gitHubClient.getGitHubStatus()).thenReturn(GitHubStatus.OPERATIONAL);

        mockMvc.perform(get("/api/v1/excuses")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.excuse").exists())
                .andExpect(jsonPath("$.category").exists())
                .andExpect(jsonPath("$.conditions").exists())
;
    }

    @Test
    void shouldReturnExcuseWhenGitHubIsDown() throws Exception {
        when(weatherClient.getWeatherCondition("Almaty")).thenReturn(WeatherCondition.CLEAR);
        when(gitHubClient.getGitHubStatus()).thenReturn(GitHubStatus.MAJOR_OUTAGE);

        mockMvc.perform(get("/api/v1/excuses")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.excuse").exists())
                .andExpect(jsonPath("$.category").exists())
                .andExpect(jsonPath("$.conditions").exists())
;
    }

    @Test
    void shouldReturnExcuseWhenGitHubIsDegraded() throws Exception {
        when(weatherClient.getWeatherCondition("Almaty")).thenReturn(WeatherCondition.CLEAR);
        when(gitHubClient.getGitHubStatus()).thenReturn(GitHubStatus.DEGRADED);

        mockMvc.perform(get("/api/v1/excuses")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.excuse").exists())
                .andExpect(jsonPath("$.category").exists())
                .andExpect(jsonPath("$.conditions").exists())
;
    }

    @Test
    void shouldReturnExcuseWhenBothExternalServicesHaveIssues() throws Exception {
        when(weatherClient.getWeatherCondition("Almaty")).thenReturn(WeatherCondition.STORM);
        when(gitHubClient.getGitHubStatus()).thenReturn(GitHubStatus.PARTIAL_OUTAGE);

        mockMvc.perform(get("/api/v1/excuses")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.excuse").exists())
                .andExpect(jsonPath("$.category").exists())
                .andExpect(jsonPath("$.conditions").exists())
                .andExpect(jsonPath("$.alternativeExcuses").exists())
                .andExpect(jsonPath("$.alternativeExcuses").isArray());
    }

    @Test
    void shouldHandleExternalApiErrors() throws Exception {
        when(weatherClient.getWeatherCondition("Almaty")).thenThrow(new RuntimeException("Weather API error"));
        when(gitHubClient.getGitHubStatus()).thenThrow(new RuntimeException("GitHub API error"));

        mockMvc.perform(get("/api/v1/excuses")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.excuse").exists())
                .andExpect(jsonPath("$.category").exists())
                .andExpect(jsonPath("$.alternativeExcuses").exists())
                .andExpect(jsonPath("$.alternativeExcuses").isArray());
    }

    @Test
    void shouldHandleInvalidCategoryGracefully() throws Exception {
        mockMvc.perform(get("/api/v1/excuses")
                        .param("category", "invalid_category")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/api/v1/excuses"))
                .andExpect(jsonPath("$.status").value(400));
    }
}