package com.jira.demo.dto;

import com.jira.demo.entity.ProjectMember;
import com.jira.demo.entity.ProjectRole;

public record ProjectMemberResponse(
        Long userId,
        String name,
        String email,
        ProjectRole role
) {
    public static ProjectMemberResponse from(ProjectMember m) {
        return new ProjectMemberResponse(
                m.getUser().getId(),
                m.getUser().getName(),
                m.getUser().getEmail(),
                m.getRole()
        );
    }
}