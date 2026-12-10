package com.jira.demo.dto;

import com.jira.demo.entity.Role;
import jakarta.validation.constraints.NotNull;

public record RoleUpdateRequest(
        @NotNull(message = "Role is Required" )Role role)
 {}

