package com.jira.demo.dto;

import com.jira.demo.entity.ProjectRole;
import jakarta.validation.constraints.NotNull;

public record AddProjectMemberRequest(
        @NotNull(message = "userId is required")
        Long userId,

        @NotNull(message = "role is required")
        ProjectRole role
) {
}