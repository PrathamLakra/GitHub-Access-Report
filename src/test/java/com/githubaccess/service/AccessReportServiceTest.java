package com.githubaccess.service;

import com.githubaccess.dto.UserAccess;
import com.githubaccess.model.Collaborator;
import com.githubaccess.model.GitHubRepo;
import com.githubaccess.model.Permissions;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AccessReportServiceTest {

    @Test
    void generateAccessReportAggregatesCollaboratorsAndMapsPermissions() {
        GitHubRepo repoOne = new GitHubRepo();
        repoOne.setFullName("octo/app");

        GitHubRepo repoTwo = new GitHubRepo();
        repoTwo.setFullName("octo/tools");

        Permissions adminPermissions = new Permissions();
        adminPermissions.setAdmin(true);

        Permissions readPermissions = new Permissions();
        readPermissions.setPull(true);

        Collaborator alice = new Collaborator();
        alice.setLogin("alice");
        alice.setPermissions(adminPermissions);

        Collaborator bob = new Collaborator();
        bob.setLogin("bob");
        bob.setPermissions(readPermissions);

        StubGitHubService stubGitHubService = new StubGitHubService(List.of(repoOne, repoTwo), List.of(
                new RepoCollaboratorData("octo", "app", List.of(alice)),
                new RepoCollaboratorData("octo", "tools", List.of(bob))
        ));

        AccessReportService accessReportService = new AccessReportService(stubGitHubService);

        Mono<List<UserAccess>> result = accessReportService.generateAccessReport("octo");

        List<UserAccess> users = result.block();

        assertThat(users).hasSize(2);
        assertThat(users.get(0).getUsername()).isEqualTo("alice");
        assertThat(users.get(0).getRepositories()).extracting(repo -> repo.getRepository()).containsExactly("app");
        assertThat(users.get(0).getRepositories()).extracting(repo -> repo.getPermission()).containsExactly("admin");
        assertThat(users.get(1).getUsername()).isEqualTo("bob");
        assertThat(users.get(1).getRepositories()).extracting(repo -> repo.getRepository()).containsExactly("tools");
        assertThat(users.get(1).getRepositories()).extracting(repo -> repo.getPermission()).containsExactly("read");
    }

    private static class StubGitHubService extends GitHubService {
        private final List<GitHubRepo> repos;
        private final List<RepoCollaboratorData> collaboratorData;

        private StubGitHubService(List<GitHubRepo> repos, List<RepoCollaboratorData> collaboratorData) {
            super("token", "https://api.github.com");
            this.repos = repos;
            this.collaboratorData = collaboratorData;
        }

        @Override
        public Flux<GitHubRepo> getOrganizationRepos(String org) {
            return Flux.fromIterable(repos);
        }

        @Override
        public Flux<Collaborator> getRepoCollaborators(String owner, String repo) {
            return Flux.fromIterable(collaboratorData.stream()
                    .filter(data -> data.owner.equals(owner) && data.repo.equals(repo))
                    .findFirst()
                    .map(data -> data.collaborators)
                    .orElse(List.of()));
        }
    }

    private record RepoCollaboratorData(String owner, String repo, List<Collaborator> collaborators) {
    }
}
