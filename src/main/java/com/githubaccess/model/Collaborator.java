package com.githubaccess.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Collaborator {
    private String login;
    private String type;
    private Permissions permissions;
}