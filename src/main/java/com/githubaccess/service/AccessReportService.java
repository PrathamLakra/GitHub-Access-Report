package com.githubaccess.service;

import com.githubaccess.dto.RepoAccess;
import com.githubaccess.dto.UserAccess;
import com.githubaccess.model.Collaborator;
import com.githubaccess.model.GitHubRepo;
import com.githubaccess.model.Permissions;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.function.Tuple2;
import reactor.util.function.Tuples;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class AccessReportService {

    private final GitHubService gitHubService;

    public AccessReportService(GitHubService gitHubService) {
        this.gitHubService = gitHubService;
    }

    public Mono<List<UserAccess>> generateAccessReport(String org) {
        return gitHubService.getOrganizationRepos(org)
                .flatMap(repo -> {
                    String[] parts = repo.getFullName().split("/");
                    String owner = parts[0];
                    String repoName = parts[1];
                    return gitHubService.getRepoCollaborators(owner, repoName)
                            .map(collaborator -> Tuples.of(repoName, collaborator))
                            .collectList()
                            .map(list -> list);
                })
                .collectList()
                .map(allData -> aggregateAccess(allData));
    }

    private List<UserAccess> aggregateAccess(List<List<Tuple2<String, Collaborator>>> allData) {
        Map<String, List<RepoAccess>> userRepos = new ConcurrentHashMap<>();

        for (List<Tuple2<String, Collaborator>> repoCollabs : allData) {
            for (Tuple2<String, Collaborator> tuple : repoCollabs) {
                String repoName = tuple.getT1();
                Collaborator collab = tuple.getT2();
                String username = collab.getLogin();

                String permission = determinePermission(collab.getPermissions());

                userRepos.computeIfAbsent(username, k -> new ArrayList<>())
                        .add(new RepoAccess(repoName, permission));
            }
        }

        return userRepos.entrySet().stream()
                .map(entry -> new UserAccess(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(UserAccess::getUsername))
                .collect(Collectors.toList());
    }

    private String determinePermission(Permissions perms) {
        if (perms.isAdmin()) return "admin";
        if (perms.isMaintain()) return "maintain";
        if (perms.isPush()) return "write";
        if (perms.isTriage()) return "triage";
        if (perms.isPull()) return "read";
        return "read";
    }
}