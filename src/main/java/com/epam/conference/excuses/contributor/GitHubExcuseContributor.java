package com.epam.conference.excuses.contributor;

import com.epam.conference.excuses.client.GitHubStatusClient;
import com.epam.conference.excuses.context.ExcuseContext;
import com.epam.conference.excuses.model.GitHubStatus;
import com.epam.conference.excuses.service.ExcusePoolService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class GitHubExcuseContributor implements ExcuseContributor {
    
    private final GitHubStatusClient gitHubStatusClient;
    private final ExcusePoolService excusePoolService;
    
    @Override
    public void contribute(ExcuseContext context) {
        try {
            GitHubStatus githubStatus = gitHubStatusClient.getGitHubStatus();
            
            context.addCondition("github_status", githubStatus.getValue());
            
            if (githubStatus != GitHubStatus.OPERATIONAL) {
                String excuse = excusePoolService.getGitHubExcuse(githubStatus);
                context.addExcuse(excuse, "github", getPriority());
            }
            
        } catch (Exception e) {
            log.error("Error contributing GitHub data to excuse context", e);
        }
    }
    
    @Override
    public int getPriority() {
        return 80;
    }
    
}