package com.epam.conference.excuses.client;

import com.epam.conference.excuses.enums.GitHubStatus;

public interface GitHubClient {
    GitHubStatus getGitHubStatus();
}