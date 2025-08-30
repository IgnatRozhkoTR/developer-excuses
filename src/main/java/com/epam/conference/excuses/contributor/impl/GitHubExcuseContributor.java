package com.epam.conference.excuses.contributor.impl;

import com.epam.conference.excuses.client.GitHubClient;
import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.contributor.ExcuseContributor;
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
@Order(40)
@RequiredArgsConstructor
public class GitHubExcuseContributor implements ExcuseContributor {

    private final GitHubClient gitHubClient;
    private final ExcusePoolService excusePoolService;

    @Override
    public void contribute(ExcuseContext context) {
        try {
            GitHubStatus githubStatus = determineGitHubStatus();
            Map<String, String> conditions = Map.of(githubStatus.getConditionName(), githubStatus.name());
            String excuse = generateGitHubExcuse(githubStatus);
            
            if (excuse != null) {
                ExcuseCategory category = context.getRequestedCategory();
                boolean isRelevant = category == ExcuseCategory.DEPLOYMENT || category == ExcuseCategory.BUG;
                context.addExcuse(excuse, ExcuseSource.GITHUB, isRelevant);
            }
            context.addConditions(conditions);
        } catch (Exception e) {
            log.error("Error resolving GitHub excuse", e);
            Map<String, String> conditions = Map.of(OPERATIONAL.getConditionName(), OPERATIONAL.name());
            context.addConditions(conditions);
        }
    }

    @Override
    public Set<ExcuseCategory> getSupportedCategories() {
        return Set.of(ExcuseCategory.DEPLOYMENT, ExcuseCategory.BUG);
    }

    private GitHubStatus determineGitHubStatus() {
        return gitHubClient.getGitHubStatus();
    }

    private String generateGitHubExcuse(GitHubStatus githubStatus) {
        if (githubStatus != OPERATIONAL) {
            return excusePoolService.getGitHubExcuse(githubStatus);
        }
        return null;
    }
}