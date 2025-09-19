package com.epam.conference.excuses.contributor.impl;

import com.epam.conference.excuses.client.GitHubClient;
import com.epam.conference.excuses.contributor.BaseExcuseContributor;
import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.dto.ExcuseResult;
import com.epam.conference.excuses.enums.ExcuseCategory;
import com.epam.conference.excuses.enums.ExcuseSource;
import com.epam.conference.excuses.enums.GitHubStatus;
import com.epam.conference.excuses.service.ExcusePoolService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

import static com.epam.conference.excuses.enums.GitHubStatus.OPERATIONAL;

@Slf4j
@Component
@Order(30)
@RequiredArgsConstructor
public class GitHubExcuseContributor extends BaseExcuseContributor {

    private final GitHubClient gitHubClient;
    private final ExcusePoolService poolService;

    @Override
    public void contribute(ExcuseContext context) {
        try {
            GitHubStatus githubStatus = fetchGitHubStatus();
            Map<String, String> conditions = buildConditionsMap(githubStatus);
            String excuse = generateExcuseBasedOnStatus(githubStatus);

            ExcuseResult result = new ExcuseResult(excuse, conditions);
            if (result.hasExcuse()) {
                ExcuseCategory category = context.getRequestedCategory();
                boolean isRelevant = category == ExcuseCategory.DEPLOYMENT || category == ExcuseCategory.BUG;
                context.addExcuse(result.excuse(), ExcuseSource.GITHUB, isRelevant);
            }
            context.addConditions(result.conditions());
        } catch (Exception e) {
            handleErrorCase(context, e);
        }
    }

    @Override
    public Set<ExcuseCategory> getSupportedCategories() {
        return Set.of(ExcuseCategory.DEPLOYMENT, ExcuseCategory.BUG);
    }

    private GitHubStatus fetchGitHubStatus() {
        return gitHubClient.getGitHubStatus();
    }

    private Map<String, String> buildConditionsMap(GitHubStatus githubStatus) {
        return Map.of(githubStatus.getConditionName(), githubStatus.name());
    }

    private String generateExcuseBasedOnStatus(GitHubStatus githubStatus) {
        if (githubStatus != OPERATIONAL) {
            return poolService.getGitHubExcuse(githubStatus);
        }
        return null;
    }

    private void handleErrorCase(ExcuseContext context, Exception e) {
        log.error("Error resolving GitHub excuse", e);
        Map<String, String> conditions = Map.of(OPERATIONAL.getConditionName(), OPERATIONAL.name());
        ExcuseResult result = new ExcuseResult(null, conditions);
        context.addConditions(result.conditions());
    }
}