package com.epam.conference.excuses.controller;

import com.epam.conference.excuses.client.GitHubStatusClient;
import com.epam.conference.excuses.client.WeatherApiClient;
import com.epam.conference.excuses.model.ExcuseCategory;
import com.epam.conference.excuses.model.GitHubStatus;
import com.epam.conference.excuses.model.WeatherCondition;
import com.fasterxml.jackson.databind.ObjectMapper;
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

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private WeatherApiClient weatherApiClient;

    @MockBean
    private GitHubStatusClient gitHubStatusClient;

    @Test
    void shouldReturnExcuseWithoutCategory() throws Exception {
        when(weatherApiClient.getWeatherCondition("Almaty")).thenReturn(WeatherCondition.CLEAR);
        when(gitHubStatusClient.getGitHubStatus()).thenReturn(GitHubStatus.OPERATIONAL);

        MvcResult result = mockMvc.perform(get("/api/v1/excuses")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$.excuse").exists())
                .andExpect(jsonPath("$.excuse").isString())
                .andExpect(jsonPath("$.category").exists())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.conditions").exists())
                .andReturn();

        String responseJson = result.getResponse().getContentAsString();
        assertThat(responseJson).contains("excuse", "category", "timestamp", "conditions");
    }

    @ParameterizedTest
    @EnumSource(ExcuseCategory.class)
    void shouldReturnExcuseForSpecificCategory(ExcuseCategory category) throws Exception {
        when(weatherApiClient.getWeatherCondition("Almaty")).thenReturn(WeatherCondition.CLEAR);
        when(gitHubStatusClient.getGitHubStatus()).thenReturn(GitHubStatus.OPERATIONAL);

        MvcResult result = mockMvc.perform(get("/api/v1/excuses")
                        .param("category", category.getValue())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$.excuse").exists())
                .andExpect(jsonPath("$.excuse").isString())
                .andExpect(jsonPath("$.category").value(category.getValue()))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.conditions").exists())
                .andReturn();

        String responseJson = result.getResponse().getContentAsString();
        assertThat(responseJson).isNotBlank();
        
        assertThat(responseJson).contains("\"category\":\"" + category.getValue() + "\"");
    }

    @Test
    void shouldReturnExcuseWhenWeatherIsRainy() throws Exception {
        when(weatherApiClient.getWeatherCondition("Almaty")).thenReturn(WeatherCondition.RAIN);
        when(gitHubStatusClient.getGitHubStatus()).thenReturn(GitHubStatus.OPERATIONAL);

        mockMvc.perform(get("/api/v1/excuses")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.excuse").exists())
                .andExpect(jsonPath("$.category").exists())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.conditions").exists())
                .andExpect(jsonPath("$.conditions.weather").value("rain"));
    }

    @Test
    void shouldReturnExcuseWhenWeatherIsStormy() throws Exception {
        when(weatherApiClient.getWeatherCondition("Almaty")).thenReturn(WeatherCondition.STORM);
        when(gitHubStatusClient.getGitHubStatus()).thenReturn(GitHubStatus.OPERATIONAL);

        mockMvc.perform(get("/api/v1/excuses")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.excuse").exists())
                .andExpect(jsonPath("$.category").exists())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.conditions").exists())
                .andExpect(jsonPath("$.conditions.weather").value("storm"));
    }

    @Test
    void shouldReturnExcuseWhenGitHubIsDown() throws Exception {
        when(weatherApiClient.getWeatherCondition("Almaty")).thenReturn(WeatherCondition.CLEAR);
        when(gitHubStatusClient.getGitHubStatus()).thenReturn(GitHubStatus.MAJOR_OUTAGE);

        mockMvc.perform(get("/api/v1/excuses")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.excuse").exists())
                .andExpect(jsonPath("$.category").exists())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.conditions").exists())
                .andExpect(jsonPath("$.conditions.github_status").value("major_outage"));
    }

    @Test
    void shouldReturnExcuseWhenGitHubIsDegraded() throws Exception {
        when(weatherApiClient.getWeatherCondition("Almaty")).thenReturn(WeatherCondition.CLEAR);
        when(gitHubStatusClient.getGitHubStatus()).thenReturn(GitHubStatus.DEGRADED);

        mockMvc.perform(get("/api/v1/excuses")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.excuse").exists())
                .andExpect(jsonPath("$.category").exists())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.conditions").exists())
                .andExpect(jsonPath("$.conditions.github_status").value("degraded"));
    }

    @Test
    void shouldReturnExcuseWhenBothExternalServicesHaveIssues() throws Exception {
        when(weatherApiClient.getWeatherCondition("Almaty")).thenReturn(WeatherCondition.STORM);
        when(gitHubStatusClient.getGitHubStatus()).thenReturn(GitHubStatus.PARTIAL_OUTAGE);

        mockMvc.perform(get("/api/v1/excuses")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.excuse").exists())
                .andExpect(jsonPath("$.category").exists())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.conditions").exists())
                .andExpect(jsonPath("$.conditions.weather").value("storm"))
                .andExpect(jsonPath("$.conditions.github_status").value("partial_outage"));
    }

    @Test
    void shouldHandleExternalApiErrors() throws Exception {
        when(weatherApiClient.getWeatherCondition("Almaty")).thenThrow(new RuntimeException("Weather API error"));
        when(gitHubStatusClient.getGitHubStatus()).thenThrow(new RuntimeException("GitHub API error"));

        mockMvc.perform(get("/api/v1/excuses")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.excuse").exists())
                .andExpect(jsonPath("$.category").exists())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void shouldHandleInvalidCategoryGracefully() throws Exception {
        mockMvc.perform(get("/api/v1/excuses")
                        .param("category", "invalid_category")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.path").value("/api/v1/excuses"))
                .andExpect(jsonPath("$.status").value(500));
    }
}