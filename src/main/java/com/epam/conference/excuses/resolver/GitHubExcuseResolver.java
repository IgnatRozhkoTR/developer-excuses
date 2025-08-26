package com.epam.conference.excuses.resolver;

import com.epam.conference.excuses.client.GitHubClient;
import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.dto.ExcuseResult;
import com.epam.conference.excuses.enums.ExcuseSource;
import com.epam.conference.excuses.enums.GitHubStatus;
import com.epam.conference.excuses.service.ExcusePoolService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Map;

import static com.epam.conference.excuses.enums.GitHubStatus.OPERATIONAL;

@Slf4j
@Component
@Order(2)
@RequiredArgsConstructor
public class GitHubExcuseResolver implements ExcuseResolver {
    
    private final GitHubClient gitHubClient;
    private final ExcusePoolService excusePoolService;
    
    @Override
    public ExcuseResult resolve(ExcuseContext context) {
        try {
            GitHubStatus githubStatus = determineGitHubStatus();
            Map<String, String> conditions = Map.of(githubStatus.getConditionName(), githubStatus.name());
            String excuse = generateExcuse(githubStatus);
            
            return new ExcuseResult(excuse, conditions);
                    
        } catch (Exception e) {
            log.error("Error resolving GitHub excuse", e);
            Map<String, String> conditions = Map.of(OPERATIONAL.getConditionName(), OPERATIONAL.name());
            return new ExcuseResult(null, conditions);
        }
    }
    
    private GitHubStatus determineGitHubStatus() {
        return gitHubClient.getGitHubStatus();
    }
    
    private String generateExcuse(GitHubStatus githubStatus) {
        if (githubStatus != OPERATIONAL) {
            return excusePoolService.getGitHubExcuse(githubStatus);
        }
        return null;
    }
    
    @Override
    public ExcuseSource getSource() {
        return ExcuseSource.GITHUB;
    }
}