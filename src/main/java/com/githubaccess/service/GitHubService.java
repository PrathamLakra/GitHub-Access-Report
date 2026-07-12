package com.githubaccess.service;

import com.githubaccess.model.Collaborator;
import com.githubaccess.model.GitHubRepo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class GitHubService {

    private final WebClient webClient;

    public GitHubService(@Value("${github.token}") String token,
                         @Value("${github.base-url:https://api.github.com}") String baseUrl) {
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github.v3+json")
                .defaultHeader("X-GitHub-Api-Version", "2022-11-28")
                .build();
    }

    public Flux<GitHubRepo> getOrganizationRepos(String org) {
        return webClient.get()
                .uri("/orgs/{org}/repos?per_page=100", org)
                .retrieve()
                .bodyToFlux(GitHubRepo.class);
    }

    public Flux<Collaborator> getRepoCollaborators(String owner, String repo) {
        return webClient.get()
                .uri("/repos/{owner}/{repo}/collaborators?per_page=100", owner, repo)
                .retrieve()
                .bodyToFlux(Collaborator.class);
    }
}