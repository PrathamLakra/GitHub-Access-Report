package com.githubaccess.controller;

import com.githubaccess.dto.UserAccess;
import com.githubaccess.service.AccessReportService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AccessReportController {

    private final AccessReportService accessReportService;

    public AccessReportController(AccessReportService accessReportService) {
        this.accessReportService = accessReportService;
    }

    @GetMapping(value = "/access-report", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<List<UserAccess>> getAccessReport(@RequestParam String org) {
        return accessReportService.generateAccessReport(org);
    }
}