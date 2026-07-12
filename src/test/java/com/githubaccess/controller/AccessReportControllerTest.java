package com.githubaccess.controller;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;

import com.githubaccess.dto.RepoAccess;
import com.githubaccess.dto.UserAccess;
import com.githubaccess.service.AccessReportService;

import reactor.core.publisher.Mono;

class AccessReportControllerTest {

    @Test
    void getAccessReportDelegatesToServiceAndReturnsThePayload() {
        List<UserAccess> expected = List.of(new UserAccess("alice", List.of(new RepoAccess("app", "admin"))));
        AccessReportService stubService = new AccessReportService(new StubGitHubService()) {
            @Override
            public Mono<List<UserAccess>> generateAccessReport(String org) {
                return Mono.just(expected);
            }
        };

        AccessReportController accessReportController = new AccessReportController(stubService);

        Mono<List<UserAccess>> result = accessReportController.getAccessReport("octo");

        assertThat(result.block()).isEqualTo(expected);
    }

    private static class StubGitHubService extends com.githubaccess.service.GitHubService {
        private StubGitHubService() {
            super("token", "https://api.github.com");
        }
    }
}
