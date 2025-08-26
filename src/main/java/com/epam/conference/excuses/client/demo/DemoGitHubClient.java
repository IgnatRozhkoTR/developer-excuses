package com.epam.conference.excuses.client.demo;

import com.epam.conference.excuses.client.GitHubClient;
import com.epam.conference.excuses.enums.GitHubStatus;
import com.epam.conference.excuses.service.RandomService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "api.demo-mode", havingValue = "true")
public class DemoGitHubClient implements GitHubClient {
    
    private final RandomService randomService;

    @Override
    public GitHubStatus getGitHubStatus() {
        log.debug("Demo mode: returning random GitHub status");
        
        GitHubStatus[] statuses = GitHubStatus.values();
        return randomService.getRandomElement(statuses);
    }
}