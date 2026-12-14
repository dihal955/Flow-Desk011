package com.jira.demo.dto;

import com.jira.demo.entity.TaskStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record TaskPositionRequest(
        @NotNull(message = "Status is required")
        TaskStatus status,

        @Min(value = 0, message = "Position must be >= 0")
        int position
) {}