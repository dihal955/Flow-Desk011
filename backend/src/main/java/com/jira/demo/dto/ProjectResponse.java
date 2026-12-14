package com.jira.demo.dto;

import com.jira.demo.entity.Project;
import com.jira.demo.entity.ProjectRole;

public record ProjectResponse(
        Long id,
        String name,
        String projectKey,
        ProjectRole myRole
) {
    public static ProjectResponse from(Project project, ProjectRole myRole) {
        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getProjectKey(),
                myRole
        );
    }
}
