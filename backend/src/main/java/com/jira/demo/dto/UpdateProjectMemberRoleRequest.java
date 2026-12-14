package com.jira.demo.dto;

import com.jira.demo.entity.ProjectRole;
import jakarta.validation.constraints.NotNull;

public record UpdateProjectMemberRoleRequest(
        @NotNull(message = "role is required")
        ProjectRole role
) {
}